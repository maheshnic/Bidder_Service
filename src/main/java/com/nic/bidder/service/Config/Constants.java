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
    public static final String EBG_MOBILE_OTP = "EBG_REGISTRATION_MOBILE_OTP:";
    public static final String EBG_MOBILE_OTP_ATTEMPTS = "EBG_REGISTRATION_MOBILE_OTP_ATTEMPTS:";
    public static final String EBG_MOBILE_OTP_LAST_SENT = "EBG_REGISTRATION_MOBILE_OTP_LAST_SENT:";
    public static final String EBG_MOBILE_VERIFIED = "EBG_REGISTRATION_MOBILE_VERIFIED:";
    public static final String EBG_ENLISTMENT_MOBILE_OTP = "EBG_ENLISTMENT_MOBILE_OTP:";
    public static final String EBG_ENLISTMENT_MOBILE_OTP_ATTEMPTS = "EBG_ENLISTMENT_MOBILE_OTP_ATTEMPTS:";
    public static final String EBG_ENLISTMENT_MOBILE_OTP_LAST_SENT = "EBG_ENLISTMENT_MOBILE_OTP_LAST_SENT:";
    public static final String EBG_ENLISTMENT_MOBILE_VERIFIED = "EBG_ENLISTMENT_MOBILE_VERIFIED:";

    // SMS Constants
    public static final String SMS_TEMPLATE_ID = "1007161778749386892";
    public static final String SMS_APP_ID = "LCRD_001";

    // Location Type Constants
    public static final Long TRIPURA_STATE_LGD_CODE = 16L;
}
