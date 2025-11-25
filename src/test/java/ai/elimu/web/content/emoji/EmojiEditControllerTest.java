package ai.elimu.web.content.emoji;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import ai.elimu.dao.EmojiDao;
import ai.elimu.dao.EmojiContributionEventDao;
import ai.elimu.dao.WordDao;
import ai.elimu.entity.content.Emoji;
import ai.elimu.entity.content.Word;
import ai.elimu.entity.contributor.Contributor;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import jakarta.servlet.http.HttpSession;
import java.util.Collections;

import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
public class EmojiEditControllerTest {

    @Mock
    private EmojiDao emojiDao;
    @Mock
    private EmojiContributionEventDao emojiContributionEventDao;
    @Mock
    private WordDao wordDao;
    @Mock
    private HttpSession session;

    @InjectMocks
    private EmojiEditController controller;

    private MockMvc mockMvc;

    @BeforeEach
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    public void testHandleGetRequest() throws Exception {
        Emoji emoji = new Emoji();
        emoji.setId(1L);
        when(emojiDao.read(1L)).thenReturn(emoji);
        when(wordDao.readAllOrdered()).thenReturn(Collections.emptyList());

        mockMvc.perform(MockMvcRequestBuilders.get("/content/emoji/edit/1"))
                .andExpect(result -> assertEquals(200, result.getResponse().getStatus()));
    }

    @Test
    public void testEditSuccess() throws Exception {
        Emoji emoji = new Emoji();
        emoji.setId(1L);
        when(emojiDao.readByGlyph("😀")).thenReturn(null);
        when(emojiDao.read(1L)).thenReturn(emoji);
        lenient().when(session.getAttribute("contributor")).thenReturn(new Contributor());

        mockMvc.perform(MockMvcRequestBuilders.post("/content/emoji/edit/1")
                        .param("glyph", "😀")
                        .param("unicodeVersion", "1")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED_VALUE))
                .andExpect(result -> assertEquals(302, result.getResponse().getStatus()));

        verify(emojiDao).update(any(Emoji.class));
        verify(emojiContributionEventDao).create(any());
    }

    @Test
    public void testEditValidationErrorNonUnique() throws Exception {
        Emoji existingEmoji = new Emoji();
        existingEmoji.setId(2L);

        when(emojiDao.readByGlyph("😀")).thenReturn(existingEmoji);

        mockMvc.perform(MockMvcRequestBuilders.post("/content/emoji/edit/1")
                        .param("glyph", "😀")
                        .param("unicodeVersion", "1")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED_VALUE))
                .andExpect(result -> assertEquals("content/emoji/edit", result.getModelAndView().getViewName()));
    }

    @Test
    public void testEditValidationErrorUnicodeVersion() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/content/emoji/edit/1")
                        .param("glyph", "😀")
                        .param("unicodeVersion", "11")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED_VALUE))
                .andExpect(result -> assertEquals("content/emoji/edit", result.getModelAndView().getViewName()));
    }

}
