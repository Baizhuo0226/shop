from core.AgentConfig import agent
from langchain_chroma import Chroma
from langchain_community.embeddings import DashScopeEmbeddings
import os
import redis
from config.BasicConfig import basic_resource

class ResponseService:
    def __init__(self) :
        self.redis_pool = redis.ConnectionPool(
            host='localhost',
            port=6379,
            decode_responses=True,
            socket_timeout=5,
            max_connections=100
        )
    def get_ai_response(self , message : str) -> str:
        base_dir = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))

        vector_store = Chroma(
            embedding_function=DashScopeEmbeddings(dashscope_api_key=basic_resource.dashscope_api_key),
            persist_directory=os.path.join(base_dir, "resources", "chroma_db"),
            collection_name="problems",
        )

        r = redis.Redis(connection_pool=self.redis_pool)
        prompt = vector_store.similarity_search(message, 1)[-1].page_content
        if prompt is not None:
            if r.get(prompt) is None:
                res = agent.run(prompt)
                r.set(prompt, res, ex=60 * 30)
                print("redis缓存")
                return res
            else :
                print("redis获取")
                return r.get(prompt)
        else :
            return agent.run(message)
response_service = ResponseService()
#test
# print(response_service.get_ai_response("雨曦商城的货物多久能送到？"))

