package ai.elimu.web.content.emoji;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import ai.elimu.dao.EmojiDao;
import ai.elimu.entity.content.Emoji;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashSet;

import ai.elimu.entity.content.Word;
import jakarta.servlet.http.HttpServletResponse;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class EmojiCsvExportControllerTest {

    private EmojiCsvExportController controller;
    private EmojiDao emojiDao;

    @BeforeEach
    public void setup() {
        emojiDao = mock(EmojiDao.class);
        controller = new EmojiCsvExportController(emojiDao);
    }

    @Test
    public void testEmptyList() throws Exception {
        when(emojiDao.readAllOrderedById()).thenReturn(Collections.emptyList());

        ByteArrayOutputStream os = new ByteArrayOutputStream();
        HttpServletResponse response = mock(HttpServletResponse.class);

        controller.handleRequest(response, new OutputStream() {
            @Override
            public void write(int b) {
                os.write(b);
            }
        });

        String csvContent = os.toString(StandardCharsets.UTF_8);
        System.out.println("CSV CONTENT (empty):\n" + csvContent);

        assertTrue(csvContent.contains("id,glyph")); // header should exist even if empty
    }

    @Test
    public void testWithEmojiAndWords() throws Exception {
        // Mock emoji with associated words
        Emoji emoji = new Emoji();
        emoji.setId(1L);
        emoji.setGlyph("😀");
        emoji.setUnicodeVersion(13.0);
        emoji.setUnicodeEmojiVersion(13.0);

        // Fake associated words
        Word word1 = new Word();
        word1.setId(101L);
        word1.setText("happy");

        Word word2 = new Word();
        word2.setId(102L);
        word2.setText("smile");

        emoji.setWords(new HashSet<>());
        emoji.getWords().add(word1);
        emoji.getWords().add(word2);

        when(emojiDao.readAllOrderedById()).thenReturn(Collections.singletonList(emoji));

        ByteArrayOutputStream os = new ByteArrayOutputStream();
        HttpServletResponse response = mock(HttpServletResponse.class);

        controller.handleRequest(response, new OutputStream() {
            @Override
            public void write(int b) {
                os.write(b);
            }
        });

        String csvContent = os.toString(StandardCharsets.UTF_8);
        System.out.println("CSV CONTENT (emoji with words):\n" + csvContent);

        // Assertions
        assertTrue(csvContent.contains("id,glyph")); // header
        assertTrue(csvContent.contains("happy"));   // word text
        assertTrue(csvContent.contains("smile"));   // word text
        assertTrue(csvContent.contains("101"));     // word ID
        assertTrue(csvContent.contains("102"));     // word ID
    }




}
