package io.nekohasekai.sagernet.fmt.brook;

import androidx.annotation.NonNull;

import com.esotericsoftware.kryo.io.ByteBufferInput;
import com.esotericsoftware.kryo.io.ByteBufferOutput;

import org.jetbrains.annotations.NotNull;

import io.nekohasekai.sagernet.fmt.AbstractBean;
import io.nekohasekai.sagernet.fmt.KryoConverters;

public class BrookBean extends AbstractBean {

    public String password;

    @Override
    public void initializeDefaultValues() {
        super.initializeDefaultValues();
        if (password == null) password = "";
    }

    @Override
    public void serialize(ByteBufferOutput output) {
        output.writeInt(0); // version
        super.serialize(output);
        output.writeString(password);
    }

    @Override
    public void deserialize(ByteBufferInput input) {
        int version = input.readInt();
        super.deserialize(input);
        password = input.readString();
        if (version < 0 || version > 0) throw new IllegalArgumentException("Unknown brook version " + version);
    }

    @NotNull
    @Override
    public BrookBean clone() {
        return KryoConverters.deserialize(new BrookBean(), KryoConverters.serialize(this));
    }

    @Override
    public String displayName() {
        return name.isEmpty() ? "Brook" : name;
    }

    public static final Creator<BrookBean> CREATOR = new CREATOR<BrookBean>() {
        @NonNull
        @Override
        public BrookBean newInstance() {
            return new BrookBean();
        }

        @Override
        public BrookBean[] newArray(int size) {
            return new BrookBean[size];
        }
    };
}
