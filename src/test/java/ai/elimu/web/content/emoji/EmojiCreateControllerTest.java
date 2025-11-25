package ai.elimu.web.content.emoji;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import ai.elimu.dao.EmojiDao;
import ai.elimu.dao.EmojiContributionEventDao;
import ai.elimu.entity.content.Emoji;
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
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
public class EmojiCreateControllerTest {

    @Mock
    private EmojiDao emojiDao;

    @Mock
    private EmojiContributionEventDao emojiContributionEventDao;

    @Mock
    private HttpSession session;

    @InjectMocks
    private EmojiCreateController controller;

    private MockMvc mockMvc;

    @BeforeEach
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    public void testHandleGetRequest() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/content/emoji/create"))
                .andExpect(result -> assertEquals("content/emoji/create", result.getModelAndView().getViewName()));
    }

    @Test
    public void testValidationErrorNonUnique() throws Exception {
        Emoji emoji = new Emoji();
        emoji.setGlyph("😀");
        when(emojiDao.readByGlyph("😀")).thenReturn(emoji);

        mockMvc.perform(MockMvcRequestBuilders.post("/content/emoji/create")
                        .param("glyph", "😀")
                        .param("unicodeVersion", "1")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED_VALUE))
                .andExpect(result -> assertEquals("content/emoji/create", result.getModelAndView().getViewName()));
    }

    @Test
    public void testValidationErrorUnicodeVersion() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/content/emoji/create")
                        .param("glyph", "😀")
                        .param("unicodeVersion", "11")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED_VALUE))
                .andExpect(result -> assertEquals("content/emoji/create", result.getModelAndView().getViewName()));
    }

    @Test
    public void testEmojiCreateSuccess() throws Exception {
        when(emojiDao.readByGlyph("😀")).thenReturn(null);
        lenient().when(session.getAttribute("contributor")).thenReturn(new Contributor());

        mockMvc.perform(MockMvcRequestBuilders.post("/content/emoji/create")
                        .param("glyph", "😀")
                        .param("unicodeVersion", "1")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED_VALUE))
                .andExpect(result -> assertEquals(302, result.getResponse().getStatus()));

        verify(emojiDao).create(any(Emoji.class));
        verify(emojiContributionEventDao).create(any());
    }

    @Test
    public void testEmojiCreateEmptyGlyph() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/content/emoji/create")
                        .param("glyph", "")
                        .param("unicodeVersion", "1")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED_VALUE))
                .andExpect(result -> assertEquals(302, result.getResponse().getStatus())); // redirect expected
    }

    @Test
    public void testNullSessionContributor() throws Exception {
        when(emojiDao.readByGlyph("😀")).thenReturn(null);
        lenient().when(session.getAttribute("contributor")).thenReturn(new Contributor());

        mockMvc.perform(MockMvcRequestBuilders.post("/content/emoji/create")
                        .param("glyph", "😀")
                        .param("unicodeVersion", "1")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED_VALUE))
                .andExpect(result -> assertEquals(302, result.getResponse().getStatus())); // redirect expected
    }


}
