package com.bffyb;

public class App {

    public static void main(String[] args) {
        System.out.println("Інстанс 1: PUSH 10, PUSH 25, ADD, PRINT");
        byte[] program1 = new BytecodeBuilder()
                .push(10)
                .push(25)
                .add()
                .print()
                .halt()
                .build();

        VirtualMachine vm = new VirtualMachine();
        vm.execute(program1);

        System.out.println();
        System.out.println("Інстанс 2: PUSH 7, PUSH 6, MUL, PRINT");

        InstructionRegistry registry = InstructionRegistry.createDefault();
        registry.register(OpCode.MUL, vmRef -> {
            int b = vmRef.pop();
            int a = vmRef.pop();
            vmRef.push(a * b);
        });
        registry.register(OpCode.SUB, vmRef -> {
            int b = vmRef.pop();
            int a = vmRef.pop();
            vmRef.push(a - b);
        });

        byte[] program2 = new BytecodeBuilder()
                .push(7)
                .push(6)
                .emit(OpCode.MUL)
                .print()
                .halt()
                .build();

        VirtualMachine vm2 = new VirtualMachine(registry);
        vm2.execute(program2);

        System.out.println();
        System.out.println("Інстанс 3: (100 - 58) + 8 = 50");

        byte[] program3 = new BytecodeBuilder()
                .push(100)
                .push(58)
                .emit(OpCode.SUB)
                .push(8)
                .add()
                .print()
                .halt()
                .build();

        VirtualMachine vm3 = new VirtualMachine(registry);
        vm3.execute(program3);
    }
}
