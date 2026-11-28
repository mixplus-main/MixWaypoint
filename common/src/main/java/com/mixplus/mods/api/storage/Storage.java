package com.mixplus.mods.api.storage;

import java.io.IOException;
import java.nio.file.Path;

public interface Storage<T> {

    void saveFile(Path path, T data) throws IOException;

    T loadFile(Path path) throws IOException;

}
