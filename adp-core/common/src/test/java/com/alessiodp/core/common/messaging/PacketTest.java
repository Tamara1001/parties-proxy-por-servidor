package com.alessiodp.core.common.messaging;

import com.alessiodp.core.common.messaging.ADPPacket;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.ObjectInput;
import java.io.ObjectInputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

public class PacketTest {
	private static final String VERSION = "1";
	
	@Test
	public void testBuild() throws IOException {
		makePacket()
				.setType(PacketType.A)
				.build();
	}
	
	@Test
	public void testRead() throws IOException {
		PacketImpl packet = (PacketImpl) makePacket()
				.setType(PacketType.A);
		
		PacketImpl newPacket = PacketImpl.read(packet.build());
		
		assertEquals(packet, newPacket);
	}
	
	@Test
	public void testReadBasicFail() throws IOException {
		PacketImpl packet = (PacketImpl) makePacket()
				.setType(PacketType.A);
		
		PacketImpl newPacket = PacketImpl.read(packet.build());
		packet = (PacketImpl) packet.setType(PacketType.B);
		assertNotEquals(packet, newPacket);
	}
	
	private PacketImpl makePacket() {
		return (PacketImpl) new PacketImpl().setVersion(VERSION);
	}
	
	private static class PacketImpl extends ADPPacket {
		private static PacketImpl read(byte[] bytes) {
			PacketImpl ret = null;
			try (ByteArrayInputStream bis = new ByteArrayInputStream(bytes)) {
				ObjectInput in = new ObjectInputStream(bis);
				ret = (PacketImpl) in.readObject();
			} catch (Exception ex) {
				ex.printStackTrace();
			}
			return ret;
		}
	}
	
	private enum PacketType {
		A, B, C
	}
}
