package fr.univlyon1.m1if.m1if03.resas_api.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;

/**
 * DTO pour représenter un lien.
 */
@JsonSerialize(using = LinkDtoSerializer.class)
public class LinkDto {
    private final String link;
    private final boolean useHref;

    public LinkDto(String linkId, boolean useHref) {
        this.link = linkId;
        this.useHref = useHref;
    }

    public LinkDto(String linkId) {
        this.link = linkId;
        this.useHref = false;
    }

    public String getLink() {
        return link;
    }

    public boolean isUseHref() {
        return useHref;
    }

}
