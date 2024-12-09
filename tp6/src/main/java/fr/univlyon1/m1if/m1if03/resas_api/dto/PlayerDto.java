package fr.univlyon1.m1if.m1if03.resas_api.dto;

/**
 * DTO pour représenter un joueur dans une réservation.
 */
public class PlayerDto {

    private String href;

    public PlayerDto(String href) {
        this.href = href;
    }

    public String getHref() {
        return href;
    }

    public void setHref(String href) {
        this.href = href;
    }
}
