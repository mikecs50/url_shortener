package com.urlshortener.url_shortener.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class CreateShortUrlRequest {
    @NotBlank(message = "O endereço nao pode estar vazio")
    @Pattern(
        regexp = "^https?://\\S+",
        message = "O endereço deve começar por http:// ou https://"
    )
    @Size(max = 2048, message = "O endereço deve ter no maximo 2048 caracteres") 
    private String url;

    public CreateShortUrlRequest() {}
    
    public CreateShortUrlRequest(String url){
        this.url=url;
    }

    public String getUrl(){
        return url;
    }

    public void setUrl (String url){
        this.url=url;
    }
}
