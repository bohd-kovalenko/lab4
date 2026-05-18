package com.bffyb;

public final class OpCode {
    public static final byte PUSH  = 0x01;
    public static final byte ADD   = 0x02;
    public static final byte PRINT = 0x03;
    public static final byte HALT  = 0x04;
    public static final byte MUL   = 0x05;
    public static final byte SUB   = 0x06;

    private OpCode() {}
}
