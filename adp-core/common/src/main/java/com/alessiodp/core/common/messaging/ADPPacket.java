package com.alessiodp.core.common.messaging;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import org.jetbrains.annotations.NotNull;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.io.Serializable;

@EqualsAndHashCode
@ToString
public abstract class ADPPacket implements Serializable {
	@Getter private String version;
	@Getter private Enum<?> type;
	
	/**
	 * Get the name of the packet. Usually the name of the packet type.
	 *
	 * @return the name of the packet
	 */
	public @NotNull String getName() {
		return type != null ? type.name() : "UNKNOWN";
	}
	
	/**
	 * Serialize the packet as byte array
	 *
	 * @throws IOException if the deserialization fails
	 * @return the result as byte array
	 */
	public byte[] build() throws IOException {
		byte[] ret;
		try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
			ObjectOutputStream out = new ObjectOutputStream(baos);
			out.writeObject(this);
			out.flush();
			ret = baos.toByteArray();
		}
		return ret;
	}
	
	public @NotNull ADPPacket setVersion(String version) {
		this.version = version;
		return this;
	}
	
	public @NotNull ADPPacket setType(Enum<?> type) {
		this.type = type;
		return this;
	}
}
