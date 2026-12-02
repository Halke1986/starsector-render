package com.genir.renderer.bridge.version;

public class UnsupportedGLVersionException extends UnsupportedOperationException {
    public UnsupportedGLVersionException(GLVersion version) {
        super(version.name());
    }
}
