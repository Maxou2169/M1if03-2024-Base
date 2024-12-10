package fr.univlyon1.m1if.m1if03.resas_api.dto;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;

import java.io.IOException;

/**
 * Serializer pour les objets de type LinkDto.
 */
public class LinkDtoSerializer extends JsonSerializer<LinkDto> {

    @Override
    public void serialize(LinkDto value, JsonGenerator jgen, SerializerProvider serializers) throws IOException {
        jgen.writeStartObject();

        // Si useHref est vrai, on utilise "href", sinon "link"
        if (value.isUseHref()) {
            jgen.writeStringField("href", value.getLink());
        } else {
            jgen.writeStringField("link", value.getLink());
        }

        jgen.writeEndObject();
    }
}
