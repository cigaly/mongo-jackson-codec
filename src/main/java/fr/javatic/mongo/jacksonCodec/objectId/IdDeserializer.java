/*
 * Copyright 2015 Yann Le Moigne
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package fr.javatic.mongo.jacksonCodec.objectId;

import de.undercouch.bson4jackson.BsonConstants;
import de.undercouch.bson4jackson.BsonParser;
import de.undercouch.bson4jackson.types.ObjectId;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.ValueDeserializer;

public class IdDeserializer extends ValueDeserializer<String> {
    @Override
    public String deserialize(JsonParser jsonParser, DeserializationContext ctxt)
            throws JacksonException {
        if (!(jsonParser instanceof BsonParser bsonParser)) {
            return jsonParser.getValueAsString();
        }
        return deserialize(bsonParser, ctxt);
    }

    public String deserialize(BsonParser bsonParser, DeserializationContext ctxt) throws JacksonException {
        if (bsonParser.currentToken() != JsonToken.VALUE_EMBEDDED_OBJECT ||
            bsonParser.getCurrentBsonType() != BsonConstants.TYPE_OBJECTID) {
            throw ctxt.wrongTokenException(bsonParser, ObjectId.class, bsonParser.currentToken(), null);
        }

        ObjectId parsedObjectId = (ObjectId) bsonParser.getEmbeddedObject();
        int timestamp = parsedObjectId.getTimestamp();
        int randomValue1 = parsedObjectId.getRandomValue1();
        short randomValue2 = parsedObjectId.getRandomValue2();
        int counter = parsedObjectId.getCounter();

        byte[] bytes = new byte[14];
        bytes[0] = int3(timestamp);
        bytes[1] = int2(timestamp);
        bytes[2] = int1(timestamp);
        bytes[3] = int0(timestamp);
        bytes[4] = int3(randomValue1);
        bytes[5] = int2(randomValue1);
        bytes[6] = int1(randomValue1);
        bytes[7] = int0(randomValue1);
        bytes[8] = int1(randomValue2);
        bytes[9] = int0(randomValue2);
        bytes[10] = int3(counter);
        bytes[11] = int2(counter);
        bytes[12] = int1(counter);
        bytes[13] = int0(counter);

        StringBuilder buf = new StringBuilder(24);

        for (final byte b : bytes) {
            buf.append(String.format("%02x", b & 0xff));
        }

        return buf.toString();
    }

    private static byte int3(final int x) {
        return (byte) (x >> 24);
    }

    private static byte int2(final int x) {
        return (byte) (x >> 16);
    }

    private static byte int1(final int x) {
        return (byte) (x >> 8);
    }

    private static byte int0(final int x) {
        return (byte) (x);
    }
}
