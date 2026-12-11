package com.zhixu;

import java.nio.channels.*;
import java.nio.file.*;
import java.io.IOException;

final class DataDirectoryLock implements AutoCloseable {
    private final FileChannel channel;
    private final FileLock lock;
    DataDirectoryLock(Path data) throws IOException {
        Files.createDirectories(data);
        channel = FileChannel.open(data.resolve("app.lock"), StandardOpenOption.CREATE, StandardOpenOption.WRITE);
        lock = channel.tryLock();
        if (lock == null) { channel.close(); throw new IllegalStateException("知序已经在运行，当前数据目录正由另一个服务实例使用：" + data); }
    }
    public void close() throws IOException { lock.release(); channel.close(); }
}
