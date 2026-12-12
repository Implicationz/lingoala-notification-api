package com.lingosphinx.notification.service;

public record CreateResult<T>(T value, boolean created) {
}
