package com.nic.bidder.service.Config;

public final class Constants {

    // Redis keys
    public static final String OTP_KEY = "REG_BIDDER_OTP:";
    public static final String OTP_ATTEMPTS = "REG_BIDDER_OTP_ATTEMPTS:";
    public static final String OTP_LAST_SENT = "REG_BIDDER_OTP_LAST_SENT:";
    public static final String OTP_VERIFIED = "REG_BIDDER_VERIFIED:";
    public static final String OTP_LIMIT = "BIDDER_USERNAME_OTP_LIMIT:";
    public static final int VERIFIED_TTL_MIN  = 15;
    public static final String REDIS_PASSWORD_OTP_LIMIT_PREFIX = "password_otp_limit:";

    // SMS Constants
    public static final String SMS_TEMPLATE_ID = "1007161778749386892";
    public static final String SMS_APP_ID = "LCRD_001";
}
