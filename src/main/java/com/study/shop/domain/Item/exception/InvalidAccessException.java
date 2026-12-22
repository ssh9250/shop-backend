package com.study.shop.domain.Item.exception;

import com.study.shop.global.enums.ItemStatus;
import com.study.shop.global.exception.CustomException;
import com.study.shop.global.exception.ErrorCode;

public class InvalidAccessException extends CustomException {
    private InvalidAccessException(ErrorCode errorCode, Object... args) {
        super(errorCode, args);
    }

    public static InvalidAccessException notOrderable(ItemStatus itemStatus) {
        return new InvalidAccessException(ErrorCode.INVALID_ITEM_ACCESS, itemStatus);
    }

    public static InvalidAccessException reservedStatusLocked() {
        return new InvalidAccessException(ErrorCode.ITEM_RESERVED_STATUS_LOCKED);
    }

    public static InvalidAccessException notReservable(ItemStatus itemStatus) {
        return new InvalidAccessException(ErrorCode.ITEM_NOT_RESERVABLE, itemStatus);
    }

    public static InvalidAccessException notChattableTradeType() {
        return new InvalidAccessException(ErrorCode.CHAT_NOT_ALLOWED_TRADE_TYPE);
    }

    public static InvalidAccessException notChattableStatus(ItemStatus itemStatus) {
        return new InvalidAccessException(ErrorCode.CHAT_NOT_ALLOWED_ITEM_STATUS, itemStatus);
    }

}
