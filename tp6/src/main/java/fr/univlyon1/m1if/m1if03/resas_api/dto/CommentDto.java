package fr.univlyon1.m1if.m1if03.resas_api.dto;

/**
 * DTO pour représenter un commentaire sur une réservation.
 */
public class CommentDto {

    private String authorId;
    private String content;

    public CommentDto(String authorId, String content) {
        this.authorId = authorId;
        this.content = content;
    }

    public String getAuthorId() {
        return authorId;
    }

    public void setAuthorId(String authorId) {
        this.authorId = authorId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
