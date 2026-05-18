package com.bffyb;

import java.util.HashMap;
import java.util.Map;

public class InstructionRegistry {

    private final Map<Byte, InstructionHandler> handlers = new HashMap<>();

    public void register(byte opCode, InstructionHandler handler) {
        handlers.put(opCode, handler);
    }

    public InstructionHandler getHandler(byte opCode) {
        InstructionHandler h = handlers.get(opCode);
        if (h == null) {
            throw new IllegalStateException(
                    String.format("Невідома інструкція: 0x%02X", opCode));
        }
        return h;
    }

    public static InstructionRegistry createDefault() {
        InstructionRegistry r = new InstructionRegistry();

        r.register(OpCode.PUSH, vm -> {
            int value = vm.readInt();
            vm.push(value);
        });

        r.register(OpCode.ADD, vm -> {
            int b = vm.pop();
            int a = vm.pop();
            vm.push(a + b);
        });

        r.register(OpCode.PRINT, vm -> {
            int value = vm.pop();
            vm.getOutput().println(value);
        });

        r.register(OpCode.HALT, vm -> vm.setRunning(false));

        return r;
    }
}
