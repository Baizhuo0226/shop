import os
from langchain_openai import ChatOpenAI
import sqlite3
from langchain.agents import create_agent
from langchain_core.messages import HumanMessage
from langgraph.checkpoint.sqlite import SqliteSaver
from langchain_chroma import Chroma
from langchain_community.embeddings import DashScopeEmbeddings
from langchain_community.document_loaders import CSVLoader
from services.GetShopResourceService import getAllShops, getLogisticsInfo
from config.BasicConfig import basic_resource


class MyAgent:

    def __init__(self):
        base_dir = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))

        # 初始化 LLM
        self.model = ChatOpenAI(
            api_key=basic_resource.deepseek_api_key,
            base_url=basic_resource.api_base_url,
            model="deepseek-chat",
            temperature=0.2,
        )

        # 初始化工具
        self.tools = [getLogisticsInfo , getAllShops]

        # 初始化向量库
        self.vector_store = Chroma(
            embedding_function=DashScopeEmbeddings(dashscope_api_key=basic_resource.dashscope_api_key),
            persist_directory=os.path.join(base_dir, "resources", "chroma_db"),
            collection_name="shop_agent",
        )

        # 加载知识库文档
        loader = CSVLoader(
            file_path=os.path.join(base_dir, "resources", "base_knowledge.csv"),
            encoding="utf-8",
            source_column="id"
        )
        docs = loader.load()
        self.vector_store.add_documents(documents=docs)

        # 初始化 Checkpointer
        db_path = os.path.join(base_dir, "resources", "checkpointer2.db")
        os.makedirs(os.path.dirname(db_path), exist_ok=True)
        connector = sqlite3.connect(db_path, check_same_thread=False)
        self.checkpointer = SqliteSaver(connector)
        self.checkpointer.setup()

        # 创建 Agent
        self.agent = create_agent(
            model=self.model,
            tools=self.tools,
            system_prompt="你是一个专业的商品智能客服，为雨曦商城进行服务，请以温柔亲切的语气对客户的提问进行纯中文回复。\n\n重要规则：\n1. 只有当用户明确询问物流、快递、发货时间等问题时，才使用 getLogisticsInfo 工具\n2. 只有当用户要求查看商店列表、推荐店铺、浏览商品时，才使用 getAllShops 工具\n3. 对于问候、自我介绍、闲聊等简单问题，直接回答，不要调用任何工具\n如果没有准确信息就直接说不会，不要返回多于信息",
            checkpointer=self.checkpointer
        )

    def run(self, message: str, thread_id: str = "2") -> str:
        config = {"configurable": {"thread_id": thread_id}}
        response = self.agent.invoke({"messages": [HumanMessage(content=message)]}, config=config)
        result = response["messages"][-1].content
        return result.replace("\n", "")


agent = MyAgent()
# test:
# print(agent.run("四川的货物多久能送到？"))

