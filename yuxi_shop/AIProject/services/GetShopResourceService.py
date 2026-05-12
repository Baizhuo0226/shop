import requests
from langchain_chroma import Chroma
from langchain_community.embeddings import DashScopeEmbeddings
from dashscope import TextReRank
import os

def getAllShops() :
    """
    获取雨曦商城所有商店的完整信息。当用户请求推荐商店、查看商店列表、浏览商品或询问有哪些店铺时调用此工具。
    仅在用户明确要求查看商店列表、推荐店铺、浏览所有商品时使用。
    适用场景示例："有哪些店铺"、"推荐几个店"、"看看所有商店"、"我想逛逛"
    不适用场景：问候、自我介绍、物流查询、单个商品信息等其他问题
    Returns:
        所有商店的详细信息列表
    """
    print("正在获取所有商店信息")
    response = requests.post("http://localhost:1111/ai/getAllShops")
    print(response.text)
    return response.text


def getLogisticsInfo(message: str):
    """
    仅在用户明确询问物流相关问题时使用，包括：快递时效、发货时间、配送周期、运输时长。
    适用场景示例："多久能到货"、"什么时候发货"、"快递要几天"
    不适用场景：问候、自我介绍、商品推荐、商店查询等其他问题
    在知识库中搜索物流相关信息，如发货时间、配送时效等。当用户询问货物运输时间、快递相关问题时调用此工具。
    :param:用户发出的问题message
    :return: 通过向量库检索查取有关物流信息的资料，如快递发货时间等
    """
    print("正在获取物流信息")
    base_dir = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
    vector_store = Chroma(
        embedding_function=DashScopeEmbeddings(),
        persist_directory=os.path.join(base_dir, "resources", "chroma_db"),
        collection_name="shop_agent",
    )
    search = vector_store.similarity_search(message, k=10)
    documents = [doc.page_content for doc in search]

    if not documents:
        return "没有找到相关的物流信息"

    try:
        re_rank = TextReRank().call(
            model="qwen3-rerank",
            query=message,
            documents=documents,
            top_n=2,
            return_documents=True
        )

        if not re_rank or "output" not in re_rank or not re_rank["output"]:
            return "没有找到相关的物流信息"

        results = re_rank["output"].get("results")
        if not results or len(results) == 0:
            return "没有找到相关的物流信息"

        result = results[0]["document"]["text"]
        return result if result else "没有找到相关的物流信息"
    except Exception as e:
        print(f"重排序失败: {str(e)}")
        return "没有找到相关的物流信息"


