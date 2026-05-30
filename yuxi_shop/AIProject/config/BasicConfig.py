from dotenv import load_dotenv
import os

load_dotenv()

#如果想要更换配置文件，请将创建.env并填写自己的配置。
# 如果在运行过程中修改，可以终端使用uvicorn main:app --reload启动让他进行热更新或者将uvicorn的run里的reload设置为True

class BasicResource:
    def __init__(self):
        self.deepseek_api_key = os.getenv("DEEPSEEK_API_KEY")
        self.api_base_url = os.getenv("DEEPSEEK_API_BASE_URL")
        self.amap_api_key = os.getenv("AMAP_API_KEY")
        self.dashscope_api_key = os.getenv("DASHSCOPE_API_KEY")
basic_resource = BasicResource()