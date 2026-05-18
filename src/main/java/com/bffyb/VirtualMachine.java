package com.bffyb;

import java.io.PrintStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayDeque;
import java.util.Deque;

public class VirtualMachine {

    private final Deque<Integer> stack = new ArrayDeque<>();
    private byte[] program;
    private int ip;
    private boolean running;
    private final InstructionRegistry registry;
    private PrintStream output;

    public VirtualMachine(InstructionRegistry registry) {
        this.registry = registry;
        this.output = System.out;
    }

    public VirtualMachine() {
        this(InstructionRegistry.createDefault());
    }

    public void execute(byte[] bytecode) {
        this.program = bytecode;
        this.ip = 0;
        this.running = true;
        this.stack.clear();

        printEnvironmentInfo();

        while (running && ip < program.length) {
            byte opCode = program[ip++];
            InstructionHandler handler = registry.getHandler(opCode);
            handler.execute(this);
        }
    }

    public int readInt() {
        ByteBuffer buf = ByteBuffer.wrap(program, ip, 4);
        buf.order(ByteOrder.BIG_ENDIAN);
        int value = buf.getInt();
        ip += 4;
        return value;
    }

    public void push(int value) {
        stack.push(value);
    }

    public int pop() {
        if (stack.isEmpty()) {
            throw new IllegalStateException("Стек порожній - неможливо виконати pop");
        }
        return stack.pop();
    }

    public void setRunning(boolean running) {
        this.running = running;
    }

    public PrintStream getOutput() {
        return output;
    }

    public void setOutput(PrintStream output) {
        this.output = output;
    }

    private void printEnvironmentInfo() {
        String info = String.format(
                "=== ByteCode VM ===\n"
                + "OS:   %s %s (%s)\n"
                + "JVM:  %s %s\n"
                + "File separator: '%s'\n"
                + "Line separator: %s\n"
                + "===================",
                System.getProperty("os.name"),
                System.getProperty("os.version"),
                System.getProperty("os.arch"),
                System.getProperty("java.vm.name"),
                System.getProperty("java.version"),
                System.getProperty("file.separator"),
                escapeLineSep(System.getProperty("line.separator"))
        );
        output.println(info);
    }

    private static String escapeLineSep(String sep) {
        StringBuilder sb = new StringBuilder();
        for (char c : sep.toCharArray()) {
            if (c == '\n') sb.append("\\n");
            else if (c == '\r') sb.append("\\r");
            else sb.append(c);
        }
        return sb.toString();
    }
}
