import redis
from langchain_chroma import Chroma
from langchain_community.embeddings import DashScopeEmbeddings
from langchain_community.document_loaders import CSVLoader
import os

base_dir = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))

load = CSVLoader(
    file_path=os.path.join(base_dir,"resources","possibleoutput.csv"),
    encoding="utf-8",
)

docs = load.load()

vector_store = Chroma(
    embedding_function=DashScopeEmbeddings(),
    persist_directory=os.path.join(base_dir,"resources","chroma_db"),
    collection_name="problems",
)

r = redis.Redis(
    port=6379,
    host="localhost",
    decode_responses=True,
    socket_timeout=5
)

res = vector_store.similarity_search("货物多久到" , 1)
print(r.get(res[-1].page_content) == None)

