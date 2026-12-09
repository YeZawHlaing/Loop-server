package com.server.loop.service;

import com.server.loop.common.constant.OtpPurpose;

public interface OtpService {

    public void issueOtp(String email, OtpPurpose purpose);
    public void verifyOtp(String email, String rawOtp, OtpPurpose purpose);
}
