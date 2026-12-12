package com.lingosphinx.notification.service;

import com.lingosphinx.notification.domain.Receiver;
import com.lingosphinx.notification.dto.ReceiverDto;

public interface ReceiverService extends CrudService<ReceiverDto> {
    Receiver createCurrentReceiver();
}
