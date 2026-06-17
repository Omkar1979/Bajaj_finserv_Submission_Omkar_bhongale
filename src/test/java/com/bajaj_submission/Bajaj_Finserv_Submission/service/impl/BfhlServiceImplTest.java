package com.bajaj_submission.Bajaj_Finserv_Submission.service.impl;

import com.bajaj_submission.Bajaj_Finserv_Submission.dto.BfhlRequest;
import com.bajaj_submission.Bajaj_Finserv_Submission.dto.BfhlResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BfhlServiceImplTest {

    private BfhlServiceImpl bfhlService;

    @BeforeEach
    void setUp() {
        bfhlService = new BfhlServiceImpl();
    }

    @Test
    @DisplayName("Example 1: basic mixed input")
    void processExample1() {
        BfhlRequest request = new BfhlRequest(List.of("A", "1", "22", "$", "B", "7"));

        BfhlResponse response = bfhlService.process(request, "REQ-1001");

        assertTrue(response.isSuccess());
        assertEquals("REQ-1001", response.getRequestId());
        assertEquals(List.of("1", "7"), response.getOddNumbers());
        assertEquals(List.of("22"), response.getEvenNumbers());
        assertEquals(List.of("A", "B"), response.getAlphabets());
        assertEquals(List.of("$"), response.getSpecialCharacters());
        assertEquals("30", response.getSum());
        assertEquals("22", response.getLargestNumber());
        assertEquals("1", response.getSmallestNumber());
        assertEquals(2, response.getAlphabetCount());
        assertEquals(3, response.getNumberCount());
        assertEquals(1, response.getSpecialCharacterCount());
        assertFalse(response.isContainsDuplicates());
        assertEquals(6, response.getUniqueElementCount());
        assertEquals(List.of("1", "7", "22"), response.getSortedNumbers());
        assertEquals(6, response.getSummary().getTotalElementsReceived());
        assertEquals(6, response.getSummary().getValidElementsProcessed());
        assertEquals(0, response.getSummary().getInvalidElementsIgnored());
    }

    @Test
    @DisplayName("Example 2: alphanumeric strings")
    void processExample2() {
        BfhlRequest request = new BfhlRequest(
                List.of("A1B2", "100", "#", "Test123", "Z", "55"));

        BfhlResponse response = bfhlService.process(request, "REQ-1002");

        assertTrue(response.isSuccess());
        assertEquals(List.of("55"), response.getOddNumbers());
        assertEquals(List.of("100"), response.getEvenNumbers());
        assertEquals(List.of("A", "B", "T", "E", "S", "T", "Z"), response.getAlphabets());
        assertEquals(List.of("#"), response.getSpecialCharacters());
        assertEquals("155", response.getSum());
        assertEquals("100", response.getLargestNumber());
        assertEquals("55", response.getSmallestNumber());
        assertEquals(7, response.getAlphabetCount());
        assertEquals(2, response.getNumberCount());
        assertEquals(1, response.getSpecialCharacterCount());
        assertFalse(response.isContainsDuplicates());
    }

    @Test
    @DisplayName("Example 3: duplicates and ignored values")
    void processExample3() {
        BfhlRequest request = new BfhlRequest(
                Arrays.asList("10", "10", "A", "A", "", null, "&", "5"));

        BfhlResponse response = bfhlService.process(request, "REQ-1003");

        assertTrue(response.isSuccess());
        assertEquals(List.of("5"), response.getOddNumbers());
        assertEquals(List.of("10"), response.getEvenNumbers());
        assertEquals(List.of("A"), response.getAlphabets());
        assertEquals(List.of("&"), response.getSpecialCharacters());
        assertEquals("15", response.getSum());
        assertEquals("10", response.getLargestNumber());
        assertEquals("5", response.getSmallestNumber());
        assertTrue(response.isContainsDuplicates());
        assertEquals(4, response.getUniqueElementCount());
        assertEquals(8, response.getSummary().getTotalElementsReceived());
        assertEquals(6, response.getSummary().getValidElementsProcessed());
        assertEquals(2, response.getSummary().getInvalidElementsIgnored());
    }

    @Test
    @DisplayName("Example 4: negative and decimal numbers")
    void processExample4() {
        BfhlRequest request = new BfhlRequest(
                List.of("-10", "25.5", "-100.75", "B", "@", "5", "A9"));

        BfhlResponse response = bfhlService.process(request, "REQ-1004");

        assertTrue(response.isSuccess());
        assertEquals(List.of("5"), response.getOddNumbers());
        assertEquals(List.of("-10"), response.getEvenNumbers());
        assertEquals(List.of("B", "A"), response.getAlphabets());
        assertEquals(List.of("@"), response.getSpecialCharacters());
        assertEquals("-80.25", response.getSum());
        assertEquals("25.5", response.getLargestNumber());
        assertEquals("-100.75", response.getSmallestNumber());
        assertEquals(2, response.getAlphabetCount());
        assertEquals(4, response.getNumberCount());
        assertEquals(List.of("-100.75", "-10", "5", "25.5"), response.getSortedNumbers());
    }

    @Test
    @DisplayName("Example 5: comprehensive mixed payload")
    void processExample5() {
        BfhlRequest request = new BfhlRequest(Arrays.asList(
                "ABC", "123", "A1B2", "$", "%", "-50", "0", "xyz", "", null, "999", "Test99", "&"));

        BfhlResponse response = bfhlService.process(request, "REQ-1005");

        assertTrue(response.isSuccess());
        assertEquals(List.of("123", "999"), response.getOddNumbers());
        assertEquals(List.of("-50", "0"), response.getEvenNumbers());
        assertEquals(List.of("ABC", "A", "B", "XYZ", "T", "E", "S", "T"), response.getAlphabets());
        assertEquals(List.of("$", "%", "&"), response.getSpecialCharacters());
        assertEquals("1072", response.getSum());
        assertEquals("999", response.getLargestNumber());
        assertEquals("-50", response.getSmallestNumber());
        assertEquals(8, response.getAlphabetCount());
        assertEquals(4, response.getNumberCount());
        assertEquals(3, response.getSpecialCharacterCount());
        assertFalse(response.isContainsDuplicates());
        assertEquals(3, response.getVowelCount());
        assertEquals(9, response.getConsonantCount());
        assertNotNull(response.getAlphabetFrequency());
    }

    @Test
    @DisplayName("Alphabet frequency is case-insensitive")
    void alphabetFrequencyIsCaseInsensitive() {
        BfhlRequest request = new BfhlRequest(List.of("aab", "B"));

        BfhlResponse response = bfhlService.process(request, "REQ-FREQ");

        assertEquals(2, response.getAlphabetFrequency().get("A"));
        assertEquals(2, response.getAlphabetFrequency().get("B"));
    }

    @Test
    @DisplayName("Longest and shortest alphabetic values")
    void longestAndShortestAlphabeticValues() {
        BfhlRequest request = new BfhlRequest(List.of("hi", "hello", "z"));

        BfhlResponse response = bfhlService.process(request, "REQ-LEN");

        assertEquals("HELLO", response.getLongestAlphabeticValue());
        assertEquals("Z", response.getShortestAlphabeticValue());
    }

    @Test
    @DisplayName("Empty data list returns zero counts")
    void emptyDataList() {
        BfhlRequest request = new BfhlRequest(List.of());

        BfhlResponse response = bfhlService.process(request, "REQ-EMPTY");

        assertTrue(response.isSuccess());
        assertEquals("0", response.getSum());
        assertTrue(response.getOddNumbers().isEmpty());
        assertNull(response.getLargestNumber());
        assertNull(response.getSmallestNumber());
        assertNull(response.getConsonantCount());
    }

    @Test
    @DisplayName("Whitespace-only strings are ignored")
    void whitespaceOnlyStringsIgnored() {
        BfhlRequest request = new BfhlRequest(List.of("   ", "\t", "5"));

        BfhlResponse response = bfhlService.process(request, "REQ-WS");

        assertEquals(3, response.getSummary().getTotalElementsReceived());
        assertEquals(1, response.getSummary().getValidElementsProcessed());
        assertEquals(2, response.getSummary().getInvalidElementsIgnored());
    }
}
