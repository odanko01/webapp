package ai.elimu.web.content.emoji;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import ai.elimu.dao.EmojiDao;
import ai.elimu.entity.content.Emoji;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.util.Arrays;
import java.util.Collections;

import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
public class EmojiListControllerTest {

    @Mock
    private EmojiDao emojiDao;

    @InjectMocks
    private EmojiListController controller;

    private MockMvc mockMvc;

    @BeforeEach
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    public void testEmptyList() throws Exception {
        when(emojiDao.readAllOrdered()).thenReturn(Collections.emptyList());

        mockMvc.perform(MockMvcRequestBuilders.get("/content/emoji/list"))
                .andExpect(result -> assertEquals(200, result.getResponse().getStatus()));
    }

    @Test
    public void testListWithEmojis() throws Exception {
        Emoji emoji = new Emoji();
        emoji.setGlyph("😀");
        when(emojiDao.readAllOrdered()).thenReturn(Collections.singletonList(emoji));

        mockMvc.perform(MockMvcRequestBuilders.get("/content/emoji/list"))
                .andExpect(result -> assertEquals(200, result.getResponse().getStatus()));
    }

    @Test
    public void testListWithMultipleEmojis() throws Exception {
        Emoji emoji1 = new Emoji();
        emoji1.setGlyph("😀");
        Emoji emoji2 = new Emoji();
        emoji2.setGlyph("😂");

        when(emojiDao.readAllOrdered()).thenReturn(Arrays.asList(emoji1, emoji2));

        mockMvc.perform(MockMvcRequestBuilders.get("/content/emoji/list"))
                .andExpect(result -> assertEquals(200, result.getResponse().getStatus()));
    }

}
