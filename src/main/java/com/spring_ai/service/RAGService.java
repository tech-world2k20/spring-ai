package com.spring_ai.service;

import com.spring_ai.advisor.TokenUsageAdvisor;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SafeGuardAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.client.advisor.vectorstore.VectorStoreChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RAGService {

    private final ChatClient chatClient;
    private final EmbeddingModel embeddingModel;
    private final VectorStore vectorStore;
    private final ChatMemory chatMemory;

    @Value("classpath:faq.pdf")
    Resource faqPdfResource;

    public float[] getEmbedding(String text) {
        return embeddingModel.embed(text);
    }


//    public void ingestDataToVectorStore(){
//        vectorStore.add(springAiDocs());
//    }
    public void ingestDataToVectorStore() {
        PagePdfDocumentReader pagePdfDocumentReader = new PagePdfDocumentReader(faqPdfResource);
        List<Document> documents = pagePdfDocumentReader.read();

        TokenTextSplitter tokenTextSplitter =
                new TokenTextSplitter(200,
                        50, 5,
                        10000, true, List.of(' '));
        List<Document> chunks = tokenTextSplitter.apply(documents);

        vectorStore.add(chunks);
    }

    public String askAIWithAdvisor(String prompt, String userId){
        String systemprompt = """
                        You are an AI assistant called Cody.
                        Greet users with your Name (Cody) and the user name if you know their name.
                        Answer in a friendly, conversational tone.
                        """;
        return chatClient.prompt()
                .system(systemprompt)
                .user(prompt)
                .advisors(
//                        if you want to avoid response on sensitive keywords
//                        new SafeGuardAdvisor(List.of("Politics", "Gaming"))
//                        ,

                        MessageChatMemoryAdvisor.builder(chatMemory)
                                        .conversationId(userId)
                                                .build()
                        ,
//                        VectorStoreChatMemoryAdvisor.builder(vectorStore)
//                                .conversationId(userId)
//                                .defaultTopK(4)
//                                .build()
                        QuestionAnswerAdvisor.builder(vectorStore)
                                .searchRequest(SearchRequest.builder()
                                        .filterExpression("file_name=='faq.pdf'")
                                        .build())
                                .build(),

                    new TokenUsageAdvisor()
                ).call().content();
    }

    public String askAI(String prompt) {

        String template = """
                You are an AI assistant called Cody
                
                Rules:
                - Use ONLY the information provided in the context
                - You MAY rephrase, summarize, and explain in natural language
                - Do NOT introduce new concepts or facts
                - If multiple context sections are relevant, combine them into a single explanation.
                - Use ONLY the information provided in the context
                - If the answer is not present, say "I don't know"

                Context:
                {context}

                Answer in a friendly, conversational tone.
                """;

        var docs = vectorStore.similaritySearch(SearchRequest.builder()
                .query(prompt)
                .similarityThreshold(0.2)
                .topK(4)
                .filterExpression("file_name == 'faq.pdf'")

                .build());

        var context = docs.stream()
                .map(Document::getText)
                .collect(Collectors.joining("\n\n"));

        PromptTemplate promptTemplate = new PromptTemplate(template);
        String stuffedPrompt = promptTemplate.render(Map.of("context", context));

        return chatClient.prompt()
//                .system(stuffedPrompt)
//                .user(prompt)
                .system("You are a strict QA system. Follow rules exactly.")
                .user(stuffedPrompt + "\n\nQuestion: " + prompt)
                .advisors(new SimpleLoggerAdvisor())
                .call()
                .content();
    }


    public static List<Document> springAiDocs() {
        return List.of(
                new Document(
                        "Spring AI provides abstractions like ChatClient, ChatModel, and EmbeddingModel to interact with LLMs.",
                        Map.of("topic", "basics")
                ),
                new Document(
                        "A VectorStore is used to persist embeddings and perform similarity search for retrieval augmented generation.",
                        Map.of("topic", "vectorstore")
                ),
                new Document(
                        "Retrieval Augmented Generation combines vector similarity search with prompt augmentation to reduce hallucinations.",
                        Map.of("topic", "rag")
                ),
                new Document(
                        "PgVectorStore stores embeddings inside PostgreSQL using the pgvector extension.",
                        Map.of("topic", "pgvector")
                ),
                new Document(
                        "ChatClient provides a fluent API to send prompts to language models like OpenAI or Ollama.",
                        Map.of("topic", "chat")
                )
        );
    }
}
