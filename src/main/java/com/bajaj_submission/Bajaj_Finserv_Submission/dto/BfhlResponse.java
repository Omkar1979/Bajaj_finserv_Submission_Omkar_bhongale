package com.bajaj_submission.Bajaj_Finserv_Submission.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BfhlResponse {

    @JsonProperty("is_success")
    private boolean success;

    @JsonProperty("request_id")
    private String requestId;

    @JsonProperty("odd_numbers")
    private List<BigDecimal> oddNumbers;

    @JsonProperty("even_numbers")
    private List<BigDecimal> evenNumbers;

    @JsonProperty("alphabets")
    private List<String> alphabets;

    @JsonProperty("special_characters")
    private List<String> specialCharacters;

    @JsonProperty("sum")
    private BigDecimal sum;

    @JsonProperty("largest_number")
    private BigDecimal largestNumber;

    @JsonProperty("smallest_number")
    private BigDecimal smallestNumber;

    @JsonProperty("alphabet_count")
    private int alphabetCount;

    @JsonProperty("number_count")
    private int numberCount;

    @JsonProperty("special_character_count")
    private int specialCharacterCount;

    @JsonProperty("contains_duplicates")
    private boolean containsDuplicates;

    @JsonProperty("processing_time_ms")
    private long processingTimeMs;

    @JsonProperty("unique_element_count")
    private int uniqueElementCount;

    @JsonProperty("sorted_numbers")
    private List<BigDecimal> sortedNumbers;

    @JsonProperty("vowel_count")
    private int vowelCount;

    @JsonProperty("longest_alphabetic_value")
    private String longestAlphabeticValue;

    @JsonProperty("shortest_alphabetic_value")
    private String shortestAlphabeticValue;

    @JsonProperty("alphabet_frequency")
    private Map<String, Integer> alphabetFrequency;

    @JsonProperty("summary")
    private SummaryDto summary;
}
