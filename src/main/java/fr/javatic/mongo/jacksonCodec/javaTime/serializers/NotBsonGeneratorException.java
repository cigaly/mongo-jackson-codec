package fr.javatic.mongo.jacksonCodec.javaTime.serializers;

import tools.jackson.core.JacksonException;

public class NotBsonGeneratorException extends JacksonException {

    protected NotBsonGeneratorException() {
        super("BsonSerializer can only be used with BsonGenerator");
    }
}
