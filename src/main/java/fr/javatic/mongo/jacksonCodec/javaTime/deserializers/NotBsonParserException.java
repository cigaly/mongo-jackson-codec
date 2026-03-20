package fr.javatic.mongo.jacksonCodec.javaTime.deserializers;

import tools.jackson.core.JacksonException;

public class NotBsonParserException extends JacksonException {

    protected NotBsonParserException() {
        super("BsonDeserializer can only be used with BsonParser");
    }
}
