package com.wiiii.pt.plugins.common.serializer;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.wiiii.pt.plugins.common.enums.EnumInterface;

import java.io.IOException;

public class EnumValueSerializer extends JsonSerializer<EnumInterface> {

    @Override
    public void serialize(EnumInterface enumInterface, JsonGenerator jsonGenerator, SerializerProvider serializerProvider) throws IOException {
        if (enumInterface != null) {
            jsonGenerator.writeString(enumInterface.getName());
        } else {
            jsonGenerator.writeNull();
        }
    }
}
