package com.thoyee.swing.reactive;

import java.util.Objects;

public class TaskResult<T>{
    private boolean success = false;
    private String msg = null;
    private Long totalCount = 0L;
    private int page;
    private int size;
    private T data;
    private Throwable err;

    public TaskResult() {
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public Long getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(Long totalCount) {
        this.totalCount = totalCount;
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public Throwable getErr() {
        return err;
    }

    public void setErr(Throwable err) {
        this.err = err;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        TaskResult<?> that = (TaskResult<?>) o;
        return success == that.success && Objects.equals(msg, that.msg) && Objects.equals(totalCount, that.totalCount) && Objects.equals(page, that.page) && Objects.equals(size, that.size) && Objects.equals(data, that.data) && Objects.equals(err, that.err);
    }

    @Override
    public int hashCode() {
        return Objects.hash(success, msg, totalCount, page, size, data, err);
    }

    @Override
    public String toString() {
        return "TaskResult{" +
                "success=" + success +
                ", msg='" + msg + '\'' +
                ", totalCount=" + totalCount +
                ", page=" + page +
                ", size=" + size +
                ", data=" + data +
                ", err=" + err +
                '}';
    }
}
