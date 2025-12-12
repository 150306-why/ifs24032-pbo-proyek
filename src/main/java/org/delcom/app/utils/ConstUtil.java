package org.delcom.app.utils;

public class ConstUtil {
    public static final String KEY_AUTH_TOKEN = "AUTH_TOKEN";
    public static final String KEY_USER_ID = "USER_ID";

    public static final String TEMPLATE_PAGES_AUTH_LOGIN = "pages/auth/login";
    public static final String TEMPLATE_PAGES_AUTH_REGISTER = "pages/auth/register";

    // 1. Arahkan HOME ke 'pages/destinations/list' 
    // agar saat login user langsung melihat daftar wisata.
    public static final String TEMPLATE_PAGES_HOME = "pages/destinations/list";

    // 2. Tambahkan Constant untuk Detail Destinasi (Pengganti Todo Detail)
    public static final String TEMPLATE_PAGES_DESTINATIONS_DETAIL = "pages/destinations/detail";
    
    // (Opsional) Jika ingin merapikan path lainnya:
    public static final String TEMPLATE_PAGES_DESTINATIONS_FORM = "pages/destinations/form";
    public static final String TEMPLATE_PAGES_DESTINATIONS_CHART = "pages/destinations/chart";
}