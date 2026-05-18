package com.bffyb;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AppTest {

    private String runAndCapture(VirtualMachine vm, byte[] program) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        vm.setOutput(new PrintStream(baos));
        vm.execute(program);
        return baos.toString();
    }

    @Test
    void testPushAndPrint() {
        byte[] prog = new BytecodeBuilder().push(42).print().halt().build();
        String out = runAndCapture(new VirtualMachine(), prog);
        assertTrue(out.contains("42"));
    }

    @Test
    void testAdd() {
        byte[] prog = new BytecodeBuilder()
                .push(10).push(20).add().print().halt().build();
        String out = runAndCapture(new VirtualMachine(), prog);
        assertTrue(out.contains("30"));
    }

    @Test
    void testHalt() {
        byte[] prog = new BytecodeBuilder()
                .push(1).print().halt().push(999).print().build();
        String out = runAndCapture(new VirtualMachine(), prog);
        assertTrue(out.contains("1"));
        assertFalse(out.contains("999"));
    }

    @Test
    void testCustomMulInstruction() {
        InstructionRegistry registry = InstructionRegistry.createDefault();
        registry.register(OpCode.MUL, vm -> {
            int b = vm.pop();
            int a = vm.pop();
            vm.push(a * b);
        });

        byte[] prog = new BytecodeBuilder()
                .push(7).push(6).emit(OpCode.MUL).print().halt().build();
        String out = runAndCapture(new VirtualMachine(registry), prog);
        assertTrue(out.contains("42"));
    }

    @Test
    void testUnknownOpCodeThrows() {
        byte[] prog = new byte[]{(byte) 0xFF};
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> new VirtualMachine().execute(prog));
        assertTrue(ex.getMessage().contains("0xFF"));
    }

    @Test
    void testEmptyStackThrows() {
        byte[] prog = new BytecodeBuilder().add().halt().build();
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> new VirtualMachine().execute(prog));
        assertTrue(ex.getMessage().contains("порожній"));
    }
}
