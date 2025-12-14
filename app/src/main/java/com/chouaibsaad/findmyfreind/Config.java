package com.chouaibsaad.findmyfreind;

public class Config {
    public static String ip_server = "192.168.1.45";

    /**
     * IPV4 LAN
     * emulateur android:! 10.0.2.2
     * Hebergement: WWW...
     *
     */

    public static String URL_GetAll_Position = "http://" + ip_server + "/servicephp/get_all.php";
    public static String URL_Add_Location = "http://" + ip_server + "/servicephp/add_position.php";
    public static String URL_Delete_Position = "http://" + ip_server + "/servicephp/delete_position.php";
    public static String URL_Update_Position = "http://" + ip_server + "/servicephp/update_position.php";

    // Authentication URLs
    public static String URL_Login = "http://" + ip_server + "/servicephp/login.php";
    public static String URL_Register = "http://" + ip_server + "/servicephp/register.php";
}
