package com.bffyb;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;

public class BytecodeBuilder {

    private final ByteArrayOutputStream baos = new ByteArrayOutputStream();
    private final DataOutputStream dos = new DataOutputStream(baos);

    public BytecodeBuilder emit(byte opCode) {
        try {
            dos.writeByte(opCode);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return this;
    }

    public BytecodeBuilder emitInt(int value) {
        try {
            dos.writeInt(value);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return this;
    }

    public BytecodeBuilder push(int value) {
        return emit(OpCode.PUSH).emitInt(value);
    }

    public BytecodeBuilder add() {
        return emit(OpCode.ADD);
    }

    public BytecodeBuilder print() {
        return emit(OpCode.PRINT);
    }

    public BytecodeBuilder halt() {
        return emit(OpCode.HALT);
    }

    public byte[] build() {
        try {
            dos.flush();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return baos.toByteArray();
    }
}
