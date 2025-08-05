package co.in.humancloud.llms.controller;

import co.in.humancloud.llms.service.LlmCompareService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class LlmCompareController {
    @Autowired
    private LlmCompareService llmCompareService;

    @GetMapping("/compare-llms")
    public String compare(@RequestParam(defaultValue = "Explain quantum computing to a 10-year-old") String prompt) {
        try {
            llmCompareService.compareLlms(prompt);
            return "LLM comparison complete. See llm_comparison_report.md in project root.";
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }
}
