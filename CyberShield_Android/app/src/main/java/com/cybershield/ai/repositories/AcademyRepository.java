package com.cybershield.ai.repositories;

import android.content.Context;

import com.cybershield.ai.database.CyberShieldDbHelper;
import com.cybershield.ai.models.LearningProgress;
import com.cybershield.ai.models.LessonModule;
import com.cybershield.ai.models.QuizQuestion;
import com.cybershield.ai.network.ApiCallback;
import com.cybershield.ai.network.ApiClient;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Provides 5 complete Cyber Academy learning categories, quizzes, AI quiz generation,
 * and learning progress persistence.
 */
public class AcademyRepository {

    private final CyberShieldDbHelper dbHelper;
    private final ApiClient apiClient;

    public AcademyRepository(Context context) {
        this.dbHelper = CyberShieldDbHelper.getInstance(context);
        this.apiClient = new ApiClient(context);
    }

    public List<LessonModule> getAllModules() {
        List<LessonModule> modules = new ArrayList<>();

        modules.add(new LessonModule(
                "phishing",
                "1. Phishing & Scam Defense",
                "Spot fake SMS, emails, OTP traps, and brand impersonation.",
                "Phishing Spotter Badge",
                "Phishing attacks use social engineering—urgency, fear, rewards, or authority impersonation—to trick you into revealing passwords, PINs, or OTPs.\n\n"
                        + "Key Defensive Rules:\n"
                        + "• Inspect the exact domain name (e.g., paypa1-verify.xyz is NOT paypal.com).\n"
                        + "• Legitimate banks and services never ask for your OTP or PIN via SMS/WhatsApp.\n"
                        + "• Pause when a message demands immediate action ('Account suspended in 2 hours').\n"
                        + "• Navigate to sensitive accounts by typing the official address or opening the official app directly.",
                Arrays.asList(
                        new QuizQuestion(
                                "Which domain is the most likely phishing impersonation of ExampleBank?",
                                Arrays.asList("www.examplebank.com", "login-examplebank-verify.tk", "support.examplebank.com", "app.examplebank.com"),
                                1,
                                "The domain 'login-examplebank-verify.tk' uses a disposable TLD (.tk) and puts 'examplebank' inside a different root domain."
                        ),
                        new QuizQuestion(
                                "An SMS says your bank account will close in 1 hour unless you click a shortened link and enter your OTP. What should you do?",
                                Arrays.asList("Enter the OTP quickly to keep the account open", "Forward the OTP to the sender", "Ignore the link and check directly inside your official bank app", "Reply with your CNIC and PIN"),
                                2,
                                "Never use links inside urgent messages; verify directly via official apps or phone numbers."
                        ),
                        new QuizQuestion(
                                "Why do attackers create artificial urgency in phishing messages?",
                                Arrays.asList("To improve network speed", "To pressure victims into bypassing careful verification", "To encrypt the SMS automatically", "Because banks require 5-minute responses"),
                                1,
                                "Urgency triggers panic so users overlook mismatched domains and suspicious requests."
                        ),
                        new QuizQuestion(
                                "What is 'smishing'?",
                                Arrays.asList("Phishing delivered through SMS text messages", "Hardware Wi-Fi encryption", "Official app store verification", "Biometric screen lock"),
                                0,
                                "Smishing combines SMS + phishing to lure mobile users into fake websites or scam calls."
                        )
                )
        ));

        modules.add(new LessonModule(
                "passwords",
                "2. Password & 2FA Hygiene",
                "Build unbreakable passphrases and defend against credential stuffing.",
                "Vault Guardian Badge",
                "Reusing one password across websites means a single breach exposes all your accounts.\n\n"
                        + "Key Defensive Rules:\n"
                        + "• Use unique 12–16+ character passphrases for every critical service.\n"
                        + "• Enable Two-Factor Authentication (2FA) using an Authenticator app or Passkey/Hardware key rather than SMS whenever supported.\n"
                        + "• Never save passwords in plain text notes; use a reputable password manager.\n"
                        + "• A password manager only auto-fills on the exact real domain—helping prevent phishing!",
                Arrays.asList(
                        new QuizQuestion(
                                "Why is password reuse dangerous?",
                                Arrays.asList("It makes phones slower", "A breach on one minor site lets attackers access your email or bank via credential stuffing", "It disables HTTPS", "It deletes local SQLite data"),
                                1,
                                "Credential stuffing bots test leaked email/password pairs across major sites automatically."
                        ),
                        new QuizQuestion(
                                "Which 2FA method generally offers stronger protection against SIM-swapping?",
                                Arrays.asList("SMS text codes", "Authenticator TOTP app or FIDO2 Passkey", "Security question about your pet", "Sharing a PIN over email"),
                                1,
                                "Authenticator apps and FIDO2 passkeys are bound to your device rather than carrier SMS routing."
                        ),
                        new QuizQuestion(
                                "What makes a strong password or passphrase?",
                                Arrays.asList("Your birthdate + '123'", "A single dictionary word", "Length (12+ chars), uniqueness per site, and unpredictability", "Using 'Password@2026' everywhere"),
                                2,
                                "Length and uniqueness across accounts are the primary defenses against brute-force and leaks."
                        ),
                        new QuizQuestion(
                                "How does a password manager help catch lookalike phishing sites?",
                                Arrays.asList("It refuses to auto-fill credentials on mismatched domains", "It hacks the phishing server", "It disables Wi-Fi", "It removes TLS certificates"),
                                0,
                                "Password managers match exact root domains, alerting you if a site is an impostor."
                        )
                )
        ));

        modules.add(new LessonModule(
                "privacy",
                "3. Mobile Privacy & Permissions",
                "Audit camera, microphone, and location permissions like a pro.",
                "Privacy Sentinel Badge",
                "Android's permission model protects sensitive sensors—Camera, Microphone, Precise Location, and Contacts—by requiring explicit user consent.\n\n"
                        + "Key Defensive Rules:\n"
                        + "• Apply Least Privilege: a flashlight or calculator app should never need Camera, Microphone, or Location.\n"
                        + "• Choose 'While using the app' or 'Only this time' instead of 'Allow all the time' for location.\n"
                        + "• Watch Android's green privacy dot in the status bar showing active camera/mic usage.\n"
                        + "• Periodically audit permissions in Android Settings or CyberShield's Privacy Center.",
                Arrays.asList(
                        new QuizQuestion(
                                "A simple offline calculator app requests Microphone and Precise Location access. What should you do?",
                                Arrays.asList("Grant all permissions permanently", "Deny unnecessary permissions and investigate or uninstall the app", "Give it Admin access", "Turn off screen lock"),
                                1,
                                "Unnecessary sensor permissions violate the Principle of Least Privilege."
                        ),
                        new QuizQuestion(
                                "What does the green indicator dot in modern Android's top status bar signify?",
                                Arrays.asList("Battery is 100% charged", "An app is actively accessing the Camera or Microphone", "VPN is disconnected", "Bluetooth is off"),
                                1,
                                "Android displays a privacy indicator whenever Camera or Microphone sensors are active."
                        ),
                        new QuizQuestion(
                                "Which location permission option best balances privacy for a map app?",
                                Arrays.asList("Allow all the time", "While using the app", "Share with all third parties", "Disable screen PIN"),
                                1,
                                "'While using the app' limits background location tracking when the app is closed."
                        ),
                        new QuizQuestion(
                                "Can a normal non-root Android app silently revoke another app's permissions automatically?",
                                Arrays.asList("Yes, without user action", "No—Android sandboxing restricts permission changes to the user via System Settings", "Only over public Wi-Fi", "Only via QR codes"),
                                1,
                                "Android protects app isolation; CyberShield guides users directly to System App Settings."
                        )
                )
        ));

        modules.add(new LessonModule(
                "browsing",
                "4. Safe Browsing & QR Security",
                "Understand HTTPS, Punycode spoofing, and QR code hygiene.",
                "Safe Navigator Badge",
                "QR codes (Quishing) and deceptive links hide the real destination URL until decoded.\n\n"
                        + "Key Defensive Rules:\n"
                        + "• Never let a scanner open unknown QR links automatically—inspect the full URL first.\n"
                        + "• HTTPS encrypts traffic in transit, but phishing sites can ALSO have HTTPS—lock icons mean encryption, not trustworthiness!\n"
                        + "• Watch for Punycode ('xn--') domains and excessive subdomains like 'secure.paypal.com.attacker.xyz'.\n"
                        + "• Never sideload APK files from random popups or unverified links.",
                Arrays.asList(
                        new QuizQuestion(
                                "Does an HTTPS padlock icon guarantee that a website is legitimate and safe?",
                                Arrays.asList("Yes, attackers cannot get HTTPS certificates", "No—HTTPS only encrypts traffic; phishing sites also use HTTPS", "Yes, it means VirusTotal approved it", "Yes, it blocks all malware"),
                                1,
                                "HTTPS guarantees transport encryption, NOT the honesty of the site owner."
                        ),
                        new QuizQuestion(
                                "In 'login.google.com.security-check.xyz', what is the actual root domain you are visiting?",
                                Arrays.asList("google.com", "login.google", "security-check.xyz", "com.security"),
                                2,
                                "The root domain sits immediately before the path (here 'security-check.xyz'); everything to the left is a subdomain."
                        ),
                        new QuizQuestion(
                                "What is the safest workflow when scanning a QR code in public?",
                                Arrays.asList("Auto-open immediately", "Decode and inspect the URL and domain first before deciding to open", "Disable mobile antivirus", "Enter bank credentials right away"),
                                1,
                                "Inspecting the decoded destination prevents 'quishing' attacks."
                        ),
                        new QuizQuestion(
                                "Why are domains starting with 'xn--' flagged for inspection?",
                                Arrays.asList("They indicate Punycode internationalized domains that could mimic lookalike letters", "They are always government sites", "They disable TLS", "They mean offline mode"),
                                0,
                                "Homoglyph attacks substitute lookalike Unicode characters encoded as Punycode (xn--)."
                        )
                )
        ));

        modules.add(new LessonModule(
                "network",
                "5. Network & Malware Resilience",
                "Defend against public Wi-Fi risks, rogue APs, and ransomware.",
                "Network Defender Badge",
                "Public Wi-Fi networks at cafes or airports can expose unencrypted traffic or host spoofed portals.\n\n"
                        + "Key Defensive Rules:\n"
                        + "• Avoid sensitive banking over open unencrypted public Wi-Fi; prefer cellular data or a trusted VPN.\n"
                        + "• On your home router: change default admin passwords, use WPA2-AES or WPA3, and disable WPS.\n"
                        + "• Enable Private DNS (DNS-over-TLS) in Android Network Settings.\n"
                        + "• Maintain offline backups of critical files to recover from ransomware without paying ransoms.",
                Arrays.asList(
                        new QuizQuestion(
                                "Which Wi-Fi security protocol is strongest for modern home routers?",
                                Arrays.asList("Open (No password)", "WEP", "WPA3 (or WPA2-AES)", "WPS PIN only"),
                                2,
                                "WPA3 and WPA2-AES provide modern encryption, whereas WEP and open Wi-Fi are insecure."
                        ),
                        new QuizQuestion(
                                "What is the most reliable defense against losing irreplaceable files to ransomware?",
                                Arrays.asList("Paying the ransom quickly", "Keeping verified offline/cloud-versioned backups", "Disabling screen lock", "Using public Wi-Fi"),
                                1,
                                "Clean offline or immutable backups allow recovery without paying attackers."
                        ),
                        new QuizQuestion(
                                "Why should CyberShield Network Security never run unauthorized port scans on public networks?",
                                Arrays.asList("Probing third-party networks without authorization violates legal and ethical security standards", "Port scanning increases battery life", "Android requires port scanning for Wi-Fi", "It improves signal strength"),
                                0,
                                "Defensive tools stick to authorized device/connection inspection and user-documented inventories."
                        ),
                        new QuizQuestion(
                                "What does Android's Private DNS (DNS-over-TLS) protect?",
                                Arrays.asList("Encrypts DNS domain lookups against local eavesdropping/tampering", "Replaces SIM cards", "Increases camera megapixels", "Grants root access"),
                                0,
                                "DNS-over-TLS prevents local network observers from snooping on or spoofing DNS queries."
                        )
                )
        ));

        return modules;
    }

    public LessonModule getModuleById(String id) {
        for (LessonModule m : getAllModules()) {
            if (m.getId().equals(id)) return m;
        }
        return getAllModules().get(0);
    }

    public Map<String, LearningProgress> getProgressMap() {
        Map<String, LearningProgress> map = new HashMap<>();
        for (LearningProgress p : dbHelper.getAllLearningProgress()) {
            map.put(p.getCategoryId(), p);
        }
        return map;
    }

    public void saveModuleResult(LessonModule module, int score, int totalQuestions) {
        Map<String, LearningProgress> existing = getProgressMap();
        LearningProgress prev = existing.get(module.getId());
        int best = prev != null ? Math.max(prev.getBestScore(), score) : score;
        boolean passed = best >= Math.max(1, (int) Math.ceil(totalQuestions * 0.5));
        LearningProgress updated = new LearningProgress(
                module.getId(),
                module.getTitle(),
                passed || (prev != null && prev.isCompleted()),
                best,
                totalQuestions,
                module.getBadgeName(),
                System.currentTimeMillis()
        );
        dbHelper.upsertLearningProgress(updated);
    }

    public void fetchAiBonusQuiz(String categoryTitle, ApiCallback<List<QuizQuestion>> callback) {
        apiClient.generateQuiz(categoryTitle, "intermediate", 3, callback);
    }
}
