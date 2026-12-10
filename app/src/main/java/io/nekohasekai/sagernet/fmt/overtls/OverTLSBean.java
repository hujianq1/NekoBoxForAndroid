package io.nekohasekai.sagernet.fmt.overtls;

import androidx.annotation.NonNull;

import com.esotericsoftware.kryo.io.ByteBufferInput;
import com.esotericsoftware.kryo.io.ByteBufferOutput;

import org.jetbrains.annotations.NotNull;

import io.nekohasekai.sagernet.fmt.AbstractBean;
import io.nekohasekai.sagernet.fmt.KryoConverters;

public class OverTLSBean extends AbstractBean {

    public String password;

    // tunnel_path, e.g. "/secret-tunnel-path/"
    public String urlPath;
    // TLS SNI / Host header (server_domain). Empty = use serverAddress.
    public String serverDomain;
    // Optional root certificate (PEM content) for self-signed servers.
    public String certificate;
    // Skip certificate verification.
    public boolean dangerousMode;

    @Override
    public void initializeDefaultValues() {
        super.initializeDefaultValues();
        if (password == null) password = "";
        if (urlPath == null) urlPath = "";
        if (serverDomain == null) serverDomain = "";
        if (certificate == null) certificate = "";
    }

    @Override
    public void serialize(ByteBufferOutput output) {
        output.writeInt(0); // version
        super.serialize(output);
        output.writeString(password);
        output.writeString(urlPath);
        output.writeString(serverDomain);
        output.writeString(certificate);
        output.writeBoolean(dangerousMode);
    }

    @Override
    public void deserialize(ByteBufferInput input) {
        int version = input.readInt();
        super.deserialize(input);
        password = input.readString();
        urlPath = input.readString();
        serverDomain = input.readString();
        certificate = input.readString();
        dangerousMode = input.readBoolean();
        if (version < 0 || version > 0) throw new IllegalArgumentException("Unknown overtls version " + version);
    }

    @NotNull
    @Override
    public OverTLSBean clone() {
        return KryoConverters.deserialize(new OverTLSBean(), KryoConverters.serialize(this));
    }

    @Override
    public String displayName() {
        return name.isEmpty() ? "OverTLS" : name;
    }

    public static final Creator<OverTLSBean> CREATOR = new CREATOR<OverTLSBean>() {
        @NonNull
        @Override
        public OverTLSBean newInstance() {
            return new OverTLSBean();
        }

        @Override
        public OverTLSBean[] newArray(int size) {
            return new OverTLSBean[size];
        }
    };
}
