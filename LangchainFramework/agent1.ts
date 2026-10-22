import { createAgent, tool } from "langchain";
import "dotenv/config";
import z, { Schema } from "zod/v3";
import { ChatOllama } from "@langchain/ollama";

const getWeather = tool(
  (input) => {
    return `Its sunny in ${input.city}`;
  },
  {
    name: "get_weather",
    description: "Get the weather for a given city",
    schema: z.object({
      city: z.string(),
    }),
  },
);

const model = new ChatOllama({
  model: "qwen3:4b",
  temperature: 0,
});
const agent = createAgent({ model, tools: [getWeather] });

const response = await agent.invoke({
  messages: [{ role: "user", content: "What is the weather in newyork?" }],
});

console.log(response);
