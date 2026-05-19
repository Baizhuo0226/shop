from dotenv import load_dotenv
import os

load_dotenv()

class BasicResource:
    def __init__(self):
        self.deepseek_api_key = os.getenv("DEEPSEEK_API_KEY")
        self.api_base_url = os.getenv("DEEPSEEK_API_BASE_URL")
        self.amap_api_key = os.getenv("AMAP_API_KEY")
        self.dashscope_api_key = os.getenv("DASHSCOPE_API_KEY")
basic_resource = BasicResource()