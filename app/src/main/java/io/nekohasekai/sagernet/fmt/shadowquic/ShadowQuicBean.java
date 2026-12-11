package io.nekohasekai.sagernet.fmt.shadowquic;

import androidx.annotation.NonNull;

import com.esotericsoftware.kryo.io.ByteBufferInput;
import com.esotericsoftware.kryo.io.ByteBufferOutput;

import org.jetbrains.annotations.NotNull;

import io.nekohasekai.sagernet.fmt.AbstractBean;
import io.nekohasekai.sagernet.fmt.KryoConverters;

public class ShadowQuicBean extends AbstractBean {

    public String username;
    public String password;
    // JLS SNI camouflage domain; must match server jls_upstream. Empty = use serverAddress.
    public String serverName;
    // "bbr" / "cubic" / "new-reno"
    public String congestionControl;
    // QUIC 0-RTT handshake (official default: true)
    public boolean zeroRtt;
    // UDP over quic stream instead of datagram (official default: false)
    public boolean overStream;

    @Override
    public void initializeDefaultValues() {
        super.initializeDefaultValues();
        if (username == null) username = "";
        if (password == null) password = "";
        if (serverName == null) serverName = "";
        if (congestionControl == null || congestionControl.isEmpty()) congestionControl = "bbr";
    }

    @Override
    public void serialize(ByteBufferOutput output) {
        output.writeInt(0); // version
        super.serialize(output);
        output.writeString(username);
        output.writeString(password);
        output.writeString(serverName);
        output.writeString(congestionControl);
        output.writeBoolean(zeroRtt);
        output.writeBoolean(overStream);
    }

    @Override
    public void deserialize(ByteBufferInput input) {
        int version = input.readInt();
        super.deserialize(input);
        username = input.readString();
        password = input.readString();
        serverName = input.readString();
        congestionControl = input.readString();
        zeroRtt = input.readBoolean();
        overStream = input.readBoolean();
        if (version < 0 || version > 0) throw new IllegalArgumentException("Unknown shadowquic version " + version);
    }

    @NotNull
    @Override
    public ShadowQuicBean clone() {
        return KryoConverters.deserialize(new ShadowQuicBean(), KryoConverters.serialize(this));
    }

    @Override
    public String displayName() {
        return name.isEmpty() ? "ShadowQUIC" : name;
    }

    public static final Creator<ShadowQuicBean> CREATOR = new CREATOR<ShadowQuicBean>() {
        @NonNull
        @Override
        public ShadowQuicBean newInstance() {
            return new ShadowQuicBean();
        }

        @Override
        public ShadowQuicBean[] newArray(int size) {
            return new ShadowQuicBean[size];
        }
    };
}
