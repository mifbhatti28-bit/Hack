package com.example.core

import androidx.compose.runtime.Immutable

@Immutable
data class LocalizedStrings(
    val appName: String,
    val tagline: String,
    val dashboard: String,
    val aiAssistant: String,
    val academy: String,
    val websiteAnalyzer: String,
    val networkCenter: String,
    val portLab: String,
    val linuxTerminal: String,
    val vulnerabilityScanner: String,
    val sqlLab: String,
    val xssLab: String,
    val passwordChecker: String,
    val wifiAcademy: String,
    val cryptoTools: String,
    val ipDnsTool: String,
    val codeAnalyzer: String,
    val securityReports: String,
    val settings: String,
    val welcomeBack: String,
    val learningLevel: String,
    val completedLessons: String,
    val assessments: String,
    val quickTools: String,
    val recentActivity: String,
    val dailyTipTitle: String,
    val signOut: String
)

object AppStrings {
    private val english = LocalizedStrings(
        appName = "CYBER AI PRO",
        tagline = "Learn. Test. Secure. Defend.",
        dashboard = "Dashboard",
        aiAssistant = "AI Hacker Assistant",
        academy = "Ethical Hacking Academy",
        websiteAnalyzer = "Website Security Analyzer",
        networkCenter = "Network Security Center",
        portLab = "Port & Service Lab",
        linuxTerminal = "Linux Terminal Simulator",
        vulnerabilityScanner = "Vulnerability Scanner",
        sqlLab = "SQL Injection Lab",
        xssLab = "XSS Security Lab",
        passwordChecker = "Password Security Checker",
        wifiAcademy = "Wi-Fi Security Academy",
        cryptoTools = "Cryptography Tools",
        ipDnsTool = "IP & DNS Information",
        codeAnalyzer = "Code Security Analyzer",
        securityReports = "Security Reports",
        settings = "Settings",
        welcomeBack = "Welcome back, Operator",
        learningLevel = "Security Level",
        completedLessons = "Completed Lessons",
        assessments = "Assessments",
        quickTools = "Security Workstation Modules",
        recentActivity = "Recent Activity & Assessments",
        dailyTipTitle = "Defensive Security Tip",
        signOut = "Sign Out"
    )

    private val urdu = LocalizedStrings(
        appName = "CYBER AI PRO",
        tagline = "سیکھیں۔ جانچیں۔ محفوظ بنائیں۔ دفاع کریں۔",
        dashboard = "ڈیش بورڈ",
        aiAssistant = "AI ہیکر اسسٹنٹ",
        academy = "ایتھیکل ہیکنگ اکیڈمی",
        websiteAnalyzer = "ویب سائٹ سیکیورٹی اینالائزر",
        networkCenter = "نیٹ ورک سیکیورٹی سینٹر",
        portLab = "پورٹ اور سروس لیب",
        linuxTerminal = "لینکس ٹرمینل سمیولیٹر",
        vulnerabilityScanner = "ولنرایبلٹی اسکینر",
        sqlLab = "SQL انجیکشن لیب",
        xssLab = "XSS سیکیورٹی لیب",
        passwordChecker = "پاس ورڈ سیکیورٹی چیکر",
        wifiAcademy = "وائی فائی سیکیورٹی اکیڈمی",
        cryptoTools = "کرپٹوگرافی ٹولز",
        ipDnsTool = "IP اور DNS معلومات",
        codeAnalyzer = "کوڈ سیکیورٹی اینالائزر",
        securityReports = "سیکیورٹی رپورٹس",
        settings = "ترتیبات",
        welcomeBack = "خوش آمدید، سیکیورٹی آپریٹر",
        learningLevel = "سیکیورٹی لیول",
        completedLessons = "مکمل اسباق",
        assessments = "تجزیے",
        quickTools = "سیکیورٹی ورک اسٹیشن ماڈیولز",
        recentActivity = "حالیہ سرگرمیاں اور تجزیے",
        dailyTipTitle = "دفاعی سیکیورٹی مشورہ",
        signOut = "سائن آؤٹ"
    )

    fun forLanguage(langCode: String): LocalizedStrings =
        if (langCode == "ur") urdu else english
}
