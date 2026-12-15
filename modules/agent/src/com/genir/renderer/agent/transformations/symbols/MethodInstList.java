package com.genir.renderer.agent.transformations.symbols;

import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public class MethodInstList {
    private final MethodNode method;
    private List<MethodInsnNode> instructions;

    public MethodInstList(MethodNode method) {
        this.method = method;
        this.instructions = new ArrayList<>();

        for (AbstractInsnNode ins : method.instructions) {
            if (ins instanceof MethodInsnNode methodIns) {
                this.instructions.add(methodIns);
            }
        }
    }

    public MethodInstList byDesc(String descPrefix) {
        return by((method) -> method.desc.startsWith(descPrefix));
    }

    public MethodInstList byOwner(String owner) {
        return by((methodInst) -> methodInst.owner.startsWith(owner));
    }

    public MethodInstList byOpcode(int opcode ) {
        return by((methodInst) -> methodInst.getOpcode() == opcode);
    }

    public MethodInstList byIndex(int index, int assertSize) {
        if (instructions.size() != assertSize) {
            throw new AssertionError("Unexpected method instruction list size: size=[" + assertSize + "] " + makeAssertionErrorDetails());
        }

        if (instructions.size() == 1) {
            throw new AssertionError("Unnecessary byIndex selector: " + makeAssertionErrorDetails());
        }

        instructions = List.of(instructions.get(index));
        return this;
    }

    private MethodInstList by(Predicate<MethodInsnNode> predicate) {
        instructions = instructions.stream().filter(predicate).toList();
        return this;
    }

    public ClassNode getOwnerClass() {
        return Symbols.readClassNode(get().owner);
    }

    public MethodInsnNode get() {
        if (instructions.isEmpty()) {
            throw new AssertionError("Method instruction not found: " + makeAssertionErrorDetails());
        }

        if (instructions.size() != 1) {
            throw new AssertionError("Ambiguous method instructions: " + makeAssertionErrorDetails());
        }

        return instructions.get(0);
    }

    private String makeAssertionErrorDetails() {
         StringBuilder builder = new StringBuilder();

         builder.append("method=[").append(method.name).append("]");

         builder.append(", method instructions=[");
         for (int i = 0; i < instructions.size(); i++) {
             builder.append(instructions.get(i).name).append("(").append(instructions.get(i).owner).append(")");
             if (i < instructions.size() - 1) {
                 builder.append(", ");
             }
         }
         builder.append("]");

         return builder.toString();
     }
}
