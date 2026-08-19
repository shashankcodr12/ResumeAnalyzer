package com.cfs.resumeAnalyzer;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.apache.tika.Tika;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.Map;

@RestController
@RequestMapping("api/resume")
@CrossOrigin("*")
public class resumeController {
private final ChatClient chatClient;

private final Tika tika = new Tika();


public resumeController(ChatModel chatModel){
    this.chatClient = ChatClient.create(chatModel);
}
@PostMapping("/analyze")
public Map<String,Object> analyzer(@RequestParam("file")MultipartFile file) throws Exception
{
    //extract text
    String content = tika.parseToString(file.getInputStream());

    String prompt = """
                Analyze the resume text:
               
                %s
                1.Extract key skills
                2.Rate overall resume quality(1-10)
                3.suggest 3 improvements
                reply in structured JSON format.
                """.formatted(content);

    String aiResponse = chatClient.prompt()
            .user(prompt)
            .call()
            .content();

    return Map.of("analysis", aiResponse);


}

    @PostMapping("/ats-check")
    public Map<String,Object> atsMatch(
            @RequestParam("file") MultipartFile file,
            @RequestParam("jobDescription") String jobDescription
    ) throws Exception {

        String resume = tika.parseToString(file.getInputStream());

        String prompt = """
            you are an expert ATS analyzer.compare the resume and job description
            
           
            ------
            Resume:
            %s
            ------
            job Description:
            %s
            ------
            
            
            Analyze and return the structured JSON with:
            1. "atsScore" (0-100)
            2. "matchedKeywords" (list)
            3. "missingKeywords" (list)
            4. "summary"("short paragraph")
            
            keep response strictly valid Json.
            """.formatted(resume,jobDescription);


        String response = chatClient.prompt()
                .user(prompt)
                .call()
                .content();
        System.out.println("ATS RESPONSE:");
        System.out.println(response);


        return Map.of("atsReport", response);
    }
}
