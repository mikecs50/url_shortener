package com.urlshortener.url_shortener.controller;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.urlshortener.url_shortener.exception.ShortUrlNotFoundException;
import com.urlshortener.url_shortener.service.UrlService;

@WebMvcTest(UrlController.class) // só a camada web: sem BD, sem .env
class UrlControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    UrlService service; // o Service é falso: controlamos o que devolve

    // Auxiliar: envia um POST com o JSON dado
    private ResultActions postJson(String json) throws Exception {
        return mvc.perform(post("/api/shorten")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }

    private String body(String url) {
        return "{\"url\":\"" + url + "\"}";
    }

    // ---------- POST /api/shorten ----------

    @Test
    void shorten_validUrl_returns200WithShortCode() throws Exception {
        when(service.createShortUrl("https://example.com")).thenReturn("abc123");

        postJson(body("https://example.com"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.shortCode").value("abc123"))
            .andExpect(jsonPath("$.originalUrl").value("https://example.com"));
    }

    @Test
    void shorten_urlWithoutScheme_returns400() throws Exception {
        postJson(body("www.example.com"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error").value("Pedido inválido"))
            .andExpect(jsonPath("$.details.url").isArray());

        verifyNoInteractions(service); // o Service nem chegou a ser chamado
    }

    @Test
    void shorten_blankUrl_returns400() throws Exception {
        postJson(body(""))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.details.url").isArray());

        verifyNoInteractions(service);
    }

    @Test
    void shorten_urlWithSpace_returns400() throws Exception {
        postJson(body("http://exa mple.com"))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void shorten_urlWithExactly2048Chars_returns200() throws Exception {
        when(service.createShortUrl(anyString())).thenReturn("abc123");
        String url = "https://a.com/" + "a".repeat(2034); // 14 + 2034 = 2048

        postJson(body(url))
            .andExpect(status().isOk());
    }

    @Test
    void shorten_urlWith2049Chars_returns400() throws Exception {
        String url = "https://a.com/" + "a".repeat(2035); // 14 + 2035 = 2049

        postJson(body(url))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void shorten_malformedJson_returns400() throws Exception {
        postJson("{\"url\":")
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error").value("Corpo do pedido inválido"));
    }

    // ---------- GET /s/{shortCode} ----------

    @Test
    void redirect_knownCode_returns302WithLocation() throws Exception {
        when(service.getOriginalUrl("abc123")).thenReturn("https://example.com");

        mvc.perform(get("/s/abc123"))
            .andExpect(status().isFound())
            .andExpect(header().string("Location", "https://example.com"));
    }

    @Test
    void redirect_unknownCode_returns404() throws Exception {
        when(service.getOriginalUrl("naoexiste"))
            .thenThrow(new ShortUrlNotFoundException("Short URL not found: naoexiste"));

        mvc.perform(get("/s/naoexiste"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.error").value("Código não encontrado"));
    }
}