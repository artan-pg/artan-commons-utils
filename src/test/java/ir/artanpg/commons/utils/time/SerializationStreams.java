package ir.artanpg.commons.utils.time;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectStreamClass;
import java.io.ObjectStreamConstants;

final class SerializationStreams {

    private SerializationStreams() {
    }

    static Object readDirectly(Class<?> type) throws IOException, ClassNotFoundException {
        var descriptor = ObjectStreamClass.lookup(type);
        var bytes = new ByteArrayOutputStream();
        try (var stream = new DataOutputStream(bytes)) {
            stream.writeShort(ObjectStreamConstants.STREAM_MAGIC);
            stream.writeShort(ObjectStreamConstants.STREAM_VERSION);
            stream.writeByte(ObjectStreamConstants.TC_OBJECT);
            stream.writeByte(ObjectStreamConstants.TC_CLASSDESC);
            stream.writeUTF(descriptor.getName());
            stream.writeLong(descriptor.getSerialVersionUID());
            stream.writeByte(ObjectStreamConstants.SC_SERIALIZABLE);
            stream.writeShort(0);
            stream.writeByte(ObjectStreamConstants.TC_ENDBLOCKDATA);
            stream.writeByte(ObjectStreamConstants.TC_NULL);
        }
        try (var input = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            return input.readObject();
        }
    }
}
