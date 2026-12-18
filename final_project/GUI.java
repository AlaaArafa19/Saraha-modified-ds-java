package final_project;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.*;
import java.util.List;

// =====================================================================
//  SARAHA GUI : Modern Dynamic Lavender & Plum Studio (Pure Java Swing)
//  - Zero external libraries required
//  - Custom Graphics2D rounded cards, gradients, shadows & vector icons
//  - Animated hover/focus states, smooth tab fade-in & toast banners
//  - Message bubbles, filter chips, KPI overview & FIFO queue view
// =====================================================================
public class GUI extends JFrame {

    // ===== Color Palette (Soft Lavender, Iris Violet & Deep Plum) =====
    private static final Color BG_TOP         = new Color(250, 248, 255);
    private static final Color BG_BOT         = new Color(238, 232, 250);
    private static final Color BG_CARD        = Color.WHITE;
    private static final Color BG_INPUT       = new Color(246, 243, 252);
    private static final Color BG_SIDEBAR_TOP = new Color(41, 24, 68);
    private static final Color BG_SIDEBAR_BOT = new Color(72, 42, 114);

    private static final Color ACCENT         = new Color(124, 58, 237);   // Royal Violet
    private static final Color ACCENT_DARK    = new Color(104, 42, 210);   // Deep Violet
    private static final Color ACCENT_LIGHT   = new Color(167, 139, 250);  // Soft Iris
    private static final Color ACCENT_SOFT    = new Color(237, 233, 254);  // Pastel Lavender
    private static final Color ACCENT_SOFTER  = new Color(245, 242, 255);

    private static final Color TEXT_DARK      = new Color(34, 21, 55);
    private static final Color TEXT_MUTED     = new Color(110, 96, 134);
    private static final Color BORDER_SOFT    = new Color(227, 218, 245);
    private static final Color SHADOW_COLOR   = new Color(65, 36, 112, 22);

    private static final Color DANGER_BG      = new Color(253, 232, 242);
    private static final Color DANGER_TEXT    = new Color(190, 24, 93);
    private static final Color DANGER_HOVER   = new Color(249, 212, 229);
    private static final Color GOLD_BG        = new Color(254, 243, 199);
    private static final Color GOLD_TEXT      = new Color(180, 110, 12);
    private static final Color GOLD_STAR      = new Color(245, 166, 35);

    // ===== Typography =====
    private static final Font FONT_HERO       = new Font("Segoe UI", Font.BOLD, 28);
    private static final Font FONT_TITLE      = new Font("Segoe UI", Font.BOLD, 23);
    private static final Font FONT_SUBTITLE   = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_SECTION    = new Font("Segoe UI", Font.BOLD, 15);
    private static final Font FONT_BODY       = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_BODY_LG    = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font FONT_BOLD       = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font FONT_SMALL      = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font FONT_BADGE      = new Font("Segoe UI", Font.BOLD, 10);
    private static final Font FONT_STAT       = new Font("Segoe UI", Font.BOLD, 26);

    // ===== Core App & Persistence =====
    private final SarahaService app = new SarahaService();
    private final FileStorage storage = new FileStorage("users_data.txt", "saraha_state.txt");
    private User currentUser = null;

    // ===== Window Layers =====
    private final JLayeredPane layeredRoot = new JLayeredPane();
    private final CardLayout rootCards = new CardLayout();
    private final JPanel rootContainer = new JPanel(rootCards);
    private final ToastBanner toastBanner = new ToastBanner();

    // ===== Dashboard State =====
    private final Map<String, NavButton> navButtons = new LinkedHashMap<>();
    private final FadePanel pageHost = new FadePanel();
    private JLabel headerTitle;
    private JLabel headerSubtitle;
    private AvatarCircle sidebarAvatar;
    private JLabel sidebarUserName;
    private JLabel sidebarUserId;
    private String activePage = "OVERVIEW";
    private String inboxFilterSender = null;
    private String contactSearchQuery = "";
    private String prefillReceiverId = "";

    public GUI() {
        storage.load(app);

        UIManager.put("ScrollPane.border", BorderFactory.createEmptyBorder());
        setTitle("Saraha — Messaging Studio");
        setSize(1120, 710);
        setMinimumSize(new Dimension(920, 610));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                storage.save(app);
                dispose();
                System.exit(0);
            }
        });

        rootContainer.add(buildAuthScreen(), "AUTH");
        rootContainer.add(buildDashboardScreen(), "DASHBOARD");

        layeredRoot.add(rootContainer, JLayeredPane.DEFAULT_LAYER);
        layeredRoot.add(toastBanner, JLayeredPane.POPUP_LAYER);
        toastBanner.setVisible(false);

        layeredRoot.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                layoutLayers();
            }
        });

        setContentPane(layeredRoot);
        rootCards.show(rootContainer, "AUTH");
        SwingUtilities.invokeLater(this::layoutLayers);
    }

    private void layoutLayers() {
        int w = layeredRoot.getWidth();
        int h = layeredRoot.getHeight();
        rootContainer.setBounds(0, 0, w, h);
        positionToast();
    }

    private void positionToast() {
        int w = layeredRoot.getWidth();
        int h = layeredRoot.getHeight();
        Dimension pref = toastBanner.getPreferredSize();
        int tw = Math.min(Math.max(pref.width, 250), Math.max(250, w - 48));
        int th = pref.height;
        toastBanner.setBounds(w - tw - 26, h - th - 26, tw, th);
    }

    private void showToast(String message, ToastType type) {
        toastBanner.showMessage(message, type);
        positionToast();
        toastBanner.setVisible(true);
        layeredRoot.moveToFront(toastBanner);
    }

    // =====================================================================
    //  AUTH SCREEN (Animated Split Card: Sign In / Create Account)
    // =====================================================================
    private JPanel buildAuthScreen() {
        AtmosphericPanel bg = new AtmosphericPanel();
        bg.setLayout(new GridBagLayout());

        RoundedPanel shell = new RoundedPanel(26, BG_CARD, true);
        shell.setLayout(new BorderLayout());
        shell.setBorder(new EmptyBorder(0, 0, 4, 1));
        shell.setPreferredSize(new Dimension(860, 524));
        shell.setMaximumSize(new Dimension(860, 524));

        // --- Left Hero Panel ---
        GradientRoundedPanel hero = new GradientRoundedPanel(26, BG_SIDEBAR_TOP, new Color(111, 56, 198), true, false);
        hero.setPreferredSize(new Dimension(365, 520));
        hero.setLayout(new BoxLayout(hero, BoxLayout.Y_AXIS));
        hero.setBorder(new EmptyBorder(46, 38, 42, 38));

        JPanel brandMark = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        brandMark.setOpaque(false);
        brandMark.setAlignmentX(Component.LEFT_ALIGNMENT);
        brandMark.add(new BrandIcon(38));
        JLabel brandName = new JLabel("Saraha");
        brandName.setFont(new Font("Segoe UI", Font.BOLD, 22));
        brandName.setForeground(Color.WHITE);
        brandMark.add(brandName);

        JLabel heroTitle = new JLabel("<html>Private messages,<br/>effortlessly organized.</html>");
        heroTitle.setFont(new Font("Segoe UI", Font.BOLD, 27));
        heroTitle.setForeground(Color.WHITE);
        heroTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel heroDesc = new JLabel("<html>A refined workspace for messaging, smart<br/>contact ranking, and FIFO favorites.</html>");
        heroDesc.setFont(FONT_BODY_LG);
        heroDesc.setForeground(new Color(225, 214, 248));
        heroDesc.setAlignmentX(Component.LEFT_ALIGNMENT);

        hero.add(brandMark);
        hero.add(Box.createVerticalStrut(48));
        hero.add(heroTitle);
        hero.add(Box.createVerticalStrut(14));
        hero.add(heroDesc);
        hero.add(Box.createVerticalStrut(36));

        hero.add(createHeroFeature("Instant send & one-click undo stack"));
        hero.add(Box.createVerticalStrut(14));
        hero.add(createHeroFeature("Contacts ranked by message activity"));
        hero.add(Box.createVerticalStrut(14));
        hero.add(createHeroFeature("Automatic persistence on exit"));
        hero.add(Box.createVerticalGlue());

        JLabel heroFooter = new JLabel("MESSAGING STUDIO");
        heroFooter.setFont(FONT_BADGE);
        heroFooter.setForeground(new Color(196, 181, 253));
        heroFooter.setAlignmentX(Component.LEFT_ALIGNMENT);
        hero.add(heroFooter);

        // --- Right Form Panel ---
        JPanel formWrap = new JPanel(new GridBagLayout());
        formWrap.setOpaque(false);
        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setPreferredSize(new Dimension(370, 440));

        JLabel heading = new JLabel("Welcome Back");
        heading.setFont(FONT_HERO);
        heading.setForeground(TEXT_DARK);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Enter your credentials to access your studio.");
        sub.setFont(FONT_SUBTITLE);
        sub.setForeground(TEXT_MUTED);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        SegmentedToggle modeToggle = new SegmentedToggle("Sign In", "Create Account");
        modeToggle.setAlignmentX(Component.LEFT_ALIGNMENT);
        modeToggle.setMaximumSize(new Dimension(370, 42));

        RoundedTextField idField = new RoundedTextField("e.g. 1");
        RoundedTextField userField = new RoundedTextField("e.g. Alaa");
        RoundedPasswordField passField = new RoundedPasswordField("Enter your password");

        JPanel usernameBlock = new JPanel();
        usernameBlock.setOpaque(false);
        usernameBlock.setLayout(new BoxLayout(usernameBlock, BoxLayout.Y_AXIS));
        usernameBlock.setAlignmentX(Component.LEFT_ALIGNMENT);
        usernameBlock.add(createInputLabel("Username"));
        usernameBlock.add(Box.createVerticalStrut(6));
        usernameBlock.add(userField);
        usernameBlock.add(Box.createVerticalStrut(14));
        usernameBlock.setVisible(false);

        JLabel errorBanner = new JLabel(" ");
        errorBanner.setFont(FONT_SMALL);
        errorBanner.setForeground(DANGER_TEXT);
        errorBanner.setAlignmentX(Component.LEFT_ALIGNMENT);

        RoundedButton submitBtn = new RoundedButton("Sign In", ACCENT, ACCENT_DARK, Color.WHITE, 14);
        submitBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        submitBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        submitBtn.setMaximumSize(new Dimension(370, 44));
        submitBtn.setPreferredSize(new Dimension(370, 44));

        JPanel passRow = new JPanel(new BorderLayout(8, 0));
        passRow.setOpaque(false);
        passRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        passRow.setMaximumSize(new Dimension(370, 42));
        passRow.add(passField, BorderLayout.CENTER);
        RoundedButton showPassBtn = new RoundedButton("Show", BG_INPUT, ACCENT_SOFT, TEXT_MUTED, 12);
        showPassBtn.setFont(FONT_SMALL);
        showPassBtn.setPreferredSize(new Dimension(66, 42));
        final char defaultEcho = passField.getEchoChar();
        final boolean[] passVisible = {false};
        showPassBtn.addActionListener(e -> {
            passVisible[0] = !passVisible[0];
            passField.setEchoChar(passVisible[0] ? (char) 0 : defaultEcho);
            showPassBtn.setText(passVisible[0] ? "Hide" : "Show");
        });
        passRow.add(showPassBtn, BorderLayout.EAST);

        final boolean[] isRegister = {false};
        modeToggle.setOnChange(idx -> {
            isRegister[0] = (idx == 1);
            usernameBlock.setVisible(isRegister[0]);
            heading.setText(isRegister[0] ? "Create Account" : "Welcome Back");
            sub.setText(isRegister[0] ? "Set up your new Saraha account in seconds." : "Enter your credentials to access your studio.");
            submitBtn.setText(isRegister[0] ? "Create Account" : "Sign In");
            errorBanner.setText(" ");
            form.revalidate();
            form.repaint();
        });

        Runnable handleSubmit = () -> {
            String id = idField.getText().trim();
            String username = userField.getText().trim();
            String pass = new String(passField.getPassword());

            if (isRegister[0]) {
                if (id.isEmpty() || username.isEmpty() || pass.isEmpty()) {
                    errorBanner.setForeground(DANGER_TEXT);
                    errorBanner.setText("Please complete ID, username, and password.");
                    return;
                }
                if (app.register(id, username, pass)) {
                    userField.setText("");
                    passField.setText("");
                    modeToggle.selectIndex(0);
                    showToast("Account created! You can sign in now.", ToastType.SUCCESS);
                } else {
                    errorBanner.setForeground(DANGER_TEXT);
                    errorBanner.setText("That User ID is already registered.");
                    showToast("User ID already exists.", ToastType.ERROR);
                }
            } else {
                if (id.isEmpty() || pass.isEmpty()) {
                    errorBanner.setForeground(DANGER_TEXT);
                    errorBanner.setText("Please enter your User ID and password.");
                    return;
                }
                User u = app.login(id, pass);
                if (u == null) {
                    errorBanner.setForeground(DANGER_TEXT);
                    errorBanner.setText("Invalid User ID or password.");
                    showToast("Sign in failed. Check credentials.", ToastType.ERROR);
                } else {
                    currentUser = u;
                    errorBanner.setText(" ");
                    idField.setText("");
                    userField.setText("");
                    passField.setText("");
                    enterDashboard();
                }
            }
        };

        submitBtn.addActionListener(e -> handleSubmit.run());
        ActionListener enterAction = e -> handleSubmit.run();
        idField.addActionListener(enterAction);
        userField.addActionListener(enterAction);
        passField.addActionListener(enterAction);

        form.add(Box.createVerticalGlue());
        form.add(heading);
        form.add(Box.createVerticalStrut(4));
        form.add(sub);
        form.add(Box.createVerticalStrut(20));
        form.add(modeToggle);
        form.add(Box.createVerticalStrut(22));

        form.add(createInputLabel("User ID"));
        form.add(Box.createVerticalStrut(6));
        form.add(idField);
        form.add(Box.createVerticalStrut(14));
        form.add(usernameBlock);

        form.add(createInputLabel("Password"));
        form.add(Box.createVerticalStrut(6));
        form.add(passRow);
        form.add(Box.createVerticalStrut(8));
        form.add(errorBanner);
        form.add(Box.createVerticalStrut(14));
        form.add(submitBtn);
        form.add(Box.createVerticalGlue());

        formWrap.add(form);

        shell.add(hero, BorderLayout.WEST);
        shell.add(formWrap, BorderLayout.CENTER);
        bg.add(shell);
        return bg;
    }

    private JPanel createHeroFeature(String text) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(300, 26));
        p.add(new VectorIcon(IconType.CHECK_CIRCLE, 18, new Color(216, 180, 254)));
        JLabel l = new JLabel(text);
        l.setFont(FONT_BODY);
        l.setForeground(new Color(243, 238, 255));
        p.add(l);
        return p;
    }

    // =====================================================================
    //  DASHBOARD SHELL (Gradient Sidebar + Dynamic Content Host)
    // =====================================================================
    private JPanel buildDashboardScreen() {
        JPanel dash = new JPanel(new BorderLayout());

        GradientPanel sidebar = new GradientPanel(BG_SIDEBAR_TOP, BG_SIDEBAR_BOT);
        sidebar.setPreferredSize(new Dimension(252, 0));
        sidebar.setLayout(new BorderLayout());
        sidebar.setBorder(new EmptyBorder(24, 16, 20, 16));

        JPanel sideTop = new JPanel();
        sideTop.setOpaque(false);
        sideTop.setLayout(new BoxLayout(sideTop, BoxLayout.Y_AXIS));

        JPanel brandRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        brandRow.setOpaque(false);
        brandRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        brandRow.add(new BrandIcon(34));
        JPanel brandText = new JPanel();
        brandText.setOpaque(false);
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));
        JLabel bTitle = new JLabel("Saraha");
        bTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        bTitle.setForeground(Color.WHITE);
        JLabel bSub = new JLabel("MESSAGING STUDIO");
        bSub.setFont(new Font("Segoe UI", Font.BOLD, 9));
        bSub.setForeground(new Color(196, 181, 253));
        brandText.add(bTitle);
        brandText.add(bSub);
        brandRow.add(brandText);

        sideTop.add(brandRow);
        sideTop.add(Box.createVerticalStrut(26));
        sideTop.add(createNavHeader("WORKSPACE"));
        sideTop.add(Box.createVerticalStrut(4));
        sideTop.add(registerNav("OVERVIEW", "Overview", IconType.HOME));
        sideTop.add(Box.createVerticalStrut(4));
        sideTop.add(registerNav("SEND", "Send Message", IconType.SEND));

        sideTop.add(Box.createVerticalStrut(18));
        sideTop.add(createNavHeader("MESSAGES"));
        sideTop.add(Box.createVerticalStrut(4));
        sideTop.add(registerNav("SENT", "Sent Messages", IconType.OUTBOX));
        sideTop.add(Box.createVerticalStrut(4));
        sideTop.add(registerNav("INBOX", "Inbox", IconType.INBOX));

        sideTop.add(Box.createVerticalStrut(18));
        sideTop.add(createNavHeader("NETWORK"));
        sideTop.add(Box.createVerticalStrut(4));
        sideTop.add(registerNav("CONTACTS", "Contacts", IconType.CONTACTS));
        sideTop.add(Box.createVerticalStrut(4));
        sideTop.add(registerNav("FAVORITES", "Favorites", IconType.STAR));

        JPanel sideBottom = new JPanel();
        sideBottom.setOpaque(false);
        sideBottom.setLayout(new BoxLayout(sideBottom, BoxLayout.Y_AXIS));

        RoundedPanel userCard = new RoundedPanel(16, new Color(255, 255, 255, 24), false);
        userCard.setLayout(new BorderLayout(10, 0));
        userCard.setBorder(new EmptyBorder(10, 12, 10, 12));
        userCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        userCard.setMaximumSize(new Dimension(220, 62));

        sidebarAvatar = new AvatarCircle("U", 36, new Color(167, 139, 250), ACCENT);
        JPanel uMeta = new JPanel();
        uMeta.setOpaque(false);
        uMeta.setLayout(new BoxLayout(uMeta, BoxLayout.Y_AXIS));
        sidebarUserName = new JLabel("User");
        sidebarUserName.setFont(FONT_BOLD);
        sidebarUserName.setForeground(Color.WHITE);
        sidebarUserId = new JLabel("ID: -");
        sidebarUserId.setFont(FONT_SMALL);
        sidebarUserId.setForeground(new Color(216, 204, 245));
        uMeta.add(sidebarUserName);
        uMeta.add(sidebarUserId);

        userCard.add(sidebarAvatar, BorderLayout.WEST);
        userCard.add(uMeta, BorderLayout.CENTER);

        NavButton logoutBtn = new NavButton("Sign Out", IconType.LOGOUT);
        logoutBtn.setTextColor(new Color(251, 207, 232));
        logoutBtn.setHoverBg(new Color(190, 24, 93, 65));
        logoutBtn.addActionListener(e -> {
            currentUser = null;
            inboxFilterSender = null;
            contactSearchQuery = "";
            prefillReceiverId = "";
            rootCards.show(rootContainer, "AUTH");
            showToast("Signed out safely.", ToastType.INFO);
        });

        sideBottom.add(userCard);
        sideBottom.add(Box.createVerticalStrut(10));
        sideBottom.add(logoutBtn);

        sidebar.add(sideTop, BorderLayout.NORTH);
        sidebar.add(sideBottom, BorderLayout.SOUTH);

        GradientPanel rightBg = new GradientPanel(BG_TOP, BG_BOT);
        rightBg.setLayout(new BorderLayout(0, 16));
        rightBg.setBorder(new EmptyBorder(24, 28, 22, 28));

        JPanel topBar = new JPanel(new BorderLayout(12, 0));
        topBar.setOpaque(false);
        JPanel titleStack = new JPanel();
        titleStack.setOpaque(false);
        titleStack.setLayout(new BoxLayout(titleStack, BoxLayout.Y_AXIS));
        headerTitle = new JLabel("Overview");
        headerTitle.setFont(FONT_TITLE);
        headerTitle.setForeground(TEXT_DARK);
        headerSubtitle = new JLabel("Your activity at a glance");
        headerSubtitle.setFont(FONT_SUBTITLE);
        headerSubtitle.setForeground(TEXT_MUTED);
        titleStack.add(headerTitle);
        titleStack.add(Box.createVerticalStrut(2));
        titleStack.add(headerSubtitle);

        JPanel topActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        topActions.setOpaque(false);
        RoundedButton saveBtn = new RoundedButton("Save Data", BG_CARD, ACCENT_SOFT, ACCENT, 12);
        saveBtn.setStrokeColor(BORDER_SOFT);
        saveBtn.setIcon(new VectorIcon(IconType.SAVE, 15, ACCENT));
        saveBtn.setIconTextGap(7);
        saveBtn.setPreferredSize(new Dimension(126, 38));
        saveBtn.addActionListener(e -> {
            storage.save(app);
            showToast("All changes saved to files.", ToastType.SUCCESS);
        });

        RoundedButton quickSend = new RoundedButton("New Message", ACCENT, ACCENT_DARK, Color.WHITE, 12);
        quickSend.setIcon(new VectorIcon(IconType.SEND, 14, Color.WHITE));
        quickSend.setIconTextGap(7);
        quickSend.setPreferredSize(new Dimension(142, 38));
        quickSend.addActionListener(e -> navigate("SEND"));

        topActions.add(saveBtn);
        topActions.add(quickSend);

        topBar.add(titleStack, BorderLayout.WEST);
        topBar.add(topActions, BorderLayout.EAST);

        pageHost.setFadeBaseColor(new Color(244, 240, 253));

        rightBg.add(topBar, BorderLayout.NORTH);
        rightBg.add(pageHost, BorderLayout.CENTER);

        dash.add(sidebar, BorderLayout.WEST);
        dash.add(rightBg, BorderLayout.CENTER);
        return dash;
    }

    private NavButton registerNav(String key, String label, IconType icon) {
        NavButton btn = new NavButton(label, icon);
        btn.addActionListener(e -> navigate(key));
        navButtons.put(key, btn);
        return btn;
    }

    private void enterDashboard() {
        sidebarAvatar.setInitial(currentUser.getUsername());
        sidebarUserName.setText(currentUser.getUsername());
        sidebarUserId.setText("ID: " + currentUser.getId());
        rootCards.show(rootContainer, "DASHBOARD");
        navigate("OVERVIEW");
        showToast("Welcome back, " + currentUser.getUsername() + "!", ToastType.SUCCESS);
    }

    private void navigate(String key) {
        activePage = key;
        for (Map.Entry<String, NavButton> entry : navButtons.entrySet()) {
            entry.getValue().setActive(entry.getKey().equals(key));
        }

        JComponent view;
        switch (key) {
            case "SEND":
                headerTitle.setText("Send Message");
                headerSubtitle.setText("Write a new note to another user");
                view = buildSendPage();
                break;
            case "SENT":
                headerTitle.setText("Sent Messages");
                headerSubtitle.setText("Ordered latest to oldest (LIFO stack)");
                view = buildSentPage();
                break;
            case "INBOX":
                headerTitle.setText("Inbox");
                headerSubtitle.setText("Filter messages by sender and star favorites");
                view = buildInboxPage();
                break;
            case "CONTACTS":
                headerTitle.setText("Contacts");
                headerSubtitle.setText("Ranked automatically by total messages exchanged");
                view = buildContactsPage();
                break;
            case "FAVORITES":
                headerTitle.setText("Favorites");
                headerSubtitle.setText("Managed in FIFO order — oldest favorite leaves first");
                view = buildFavoritesPage();
                break;
            default:
                headerTitle.setText("Overview");
                headerSubtitle.setText("Your messaging studio at a glance");
                view = buildOverviewPage();
                break;
        }
        pageHost.showView(view);
    }

    private void refreshCurrentPageSilently() {
        navigate(activePage);
    }

    // =====================================================================
    //  PAGE 1 : OVERVIEW (Hero Banner + 4 KPI Cards + Recent Preview)
    // =====================================================================
    private JComponent buildOverviewPage() {
        VerticalPanel body = new VerticalPanel();

        List<Message> sent = currentUser.getSentLatestToOldest();
        List<Message> received = currentUser.getInbox().getAllReceivedMessages();
        List<Contact> contacts = new ArrayList<>(currentUser.getContacts().getAllContacts());
        List<Message> favorites = currentUser.getInbox().viewAllFavorites();

        GradientRoundedPanel banner = new GradientRoundedPanel(22, new Color(124, 58, 237), new Color(167, 114, 248), true, true);
        banner.setLayout(new BorderLayout(16, 0));
        banner.setBorder(new EmptyBorder(24, 28, 24, 28));
        banner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

        JPanel greetLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        greetLeft.setOpaque(false);
        greetLeft.add(new AvatarCircle(currentUser.getUsername(), 54, new Color(255, 255, 255, 65), new Color(255, 255, 255, 35)));
        JPanel greetText = new JPanel();
        greetText.setOpaque(false);
        greetText.setLayout(new BoxLayout(greetText, BoxLayout.Y_AXIS));
        JLabel gTitle = new JLabel("Hello, " + currentUser.getUsername());
        gTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        gTitle.setForeground(Color.WHITE);
        JLabel gSub = new JLabel("User ID: " + currentUser.getId() + "  •  Everything saves automatically on close");
        gSub.setFont(FONT_BODY);
        gSub.setForeground(new Color(243, 235, 255));
        greetText.add(gTitle);
        greetText.add(Box.createVerticalStrut(4));
        greetText.add(gSub);
        greetLeft.add(greetText);

        RoundedButton composeBtn = new RoundedButton("Write a Message", Color.WHITE, ACCENT_SOFT, ACCENT, 12);
        composeBtn.setPreferredSize(new Dimension(160, 40));
        composeBtn.addActionListener(e -> navigate("SEND"));
        JPanel greetRight = new JPanel(new GridBagLayout());
        greetRight.setOpaque(false);
        greetRight.add(composeBtn);

        banner.add(greetLeft, BorderLayout.CENTER);
        banner.add(greetRight, BorderLayout.EAST);

        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 16, 0));
        kpiGrid.setOpaque(false);
        kpiGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 128));

        kpiGrid.add(createStatCard("Sent Messages", String.valueOf(sent.size()), IconType.OUTBOX, ACCENT, ACCENT_SOFT, () -> navigate("SENT")));
        kpiGrid.add(createStatCard("Received", String.valueOf(received.size()), IconType.INBOX, new Color(147, 51, 234), new Color(243, 232, 255), () -> navigate("INBOX")));
        kpiGrid.add(createStatCard("Contacts", String.valueOf(contacts.size()), IconType.CONTACTS, DANGER_TEXT, DANGER_BG, () -> navigate("CONTACTS")));
        kpiGrid.add(createStatCard("Favorites", String.valueOf(favorites.size()), IconType.STAR, GOLD_TEXT, GOLD_BG, () -> navigate("FAVORITES")));

        RoundedPanel recentCard = new RoundedPanel(20, BG_CARD, true);
        recentCard.setCapHeightToPreferred(true);
        recentCard.setLayout(new BoxLayout(recentCard, BoxLayout.Y_AXIS));
        recentCard.setBorder(new EmptyBorder(20, 22, 20, 22));

        JPanel recentHead = new JPanel(new BorderLayout());
        recentHead.setOpaque(false);
        recentHead.setAlignmentX(Component.LEFT_ALIGNMENT);
        recentHead.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        JLabel rTitle = new JLabel("Recent Sent Messages");
        rTitle.setFont(FONT_SECTION);
        rTitle.setForeground(TEXT_DARK);
        RoundedButton seeAll = new RoundedButton("View All", ACCENT_SOFTER, ACCENT_SOFT, ACCENT, 10);
        seeAll.setPreferredSize(new Dimension(88, 30));
        seeAll.addActionListener(e -> navigate("SENT"));
        recentHead.add(rTitle, BorderLayout.WEST);
        recentHead.add(seeAll, BorderLayout.EAST);

        recentCard.add(recentHead);
        recentCard.add(Box.createVerticalStrut(14));

        if (sent.isEmpty()) {
            JPanel empty = createEmptyState("No messages sent yet", "Start a conversation using the Send Message button above.", IconType.SEND);
            empty.setAlignmentX(Component.LEFT_ALIGNMENT);
            recentCard.add(empty);
        } else {
            int limit = Math.min(3, sent.size());
            for (int i = 0; i < limit; i++) {
                JPanel b = createSentBubble(sent.get(i), i == 0);
                b.setAlignmentX(Component.LEFT_ALIGNMENT);
                recentCard.add(b);
                if (i < limit - 1) recentCard.add(Box.createVerticalStrut(10));
            }
        }

        body.add(banner);
        body.add(Box.createVerticalStrut(18));
        body.add(kpiGrid);
        body.add(Box.createVerticalStrut(18));
        body.add(recentCard);
        body.add(Box.createVerticalStrut(16));

        return createCleanScroll(body);
    }

    private JPanel createStatCard(String label, String value, IconType icon, Color iconColor, Color iconBg, Runnable onClick) {
        RoundedPanel card = new RoundedPanel(18, BG_CARD, true);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(18, 18, 16, 18));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.setAlignmentX(Component.LEFT_ALIGNMENT);
        RoundedPanel badge = new RoundedPanel(12, iconBg, false);
        badge.setPreferredSize(new Dimension(38, 38));
        badge.setLayout(new GridBagLayout());
        badge.add(new VectorIcon(icon, 18, iconColor));
        top.add(badge, BorderLayout.WEST);

        JLabel val = new JLabel(value);
        val.setFont(FONT_STAT);
        val.setForeground(TEXT_DARK);
        val.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lbl = new JLabel(label);
        lbl.setFont(FONT_SMALL);
        lbl.setForeground(TEXT_MUTED);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(top);
        card.add(Box.createVerticalStrut(12));
        card.add(val);
        card.add(Box.createVerticalStrut(2));
        card.add(lbl);

        card.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                card.setFillColor(ACCENT_SOFTER);
                card.setStrokeColor(ACCENT_LIGHT);
            }
            @Override public void mouseExited(MouseEvent e) {
                card.setFillColor(BG_CARD);
                card.setStrokeColor(BORDER_SOFT);
            }
            @Override public void mouseClicked(MouseEvent e) {
                onClick.run();
            }
        });
        return card;
    }

    // =====================================================================
    //  PAGE 2 : SEND MESSAGE (In-app Composer + Quick Recipient Chips)
    // =====================================================================
    private JComponent buildSendPage() {
        VerticalPanel body = new VerticalPanel();

        RoundedPanel card = new RoundedPanel(22, BG_CARD, true);
        card.setCapHeightToPreferred(true);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(28, 30, 28, 30));

        JLabel title = new JLabel("Compose a New Message");
        title.setFont(FONT_SECTION);
        title.setForeground(TEXT_DARK);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel hint = new JLabel("Pick a recipient below or enter their User ID manually.");
        hint.setFont(FONT_SMALL);
        hint.setForeground(TEXT_MUTED);
        hint.setAlignmentX(Component.LEFT_ALIGNMENT);

        RoundedTextField receiverField = new RoundedTextField("Enter receiver User ID...");
        receiverField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        if (!prefillReceiverId.isEmpty()) {
            receiverField.setText(prefillReceiverId);
            prefillReceiverId = "";
        }

        WrapPanel chipPanel = new WrapPanel(8, 8);
        chipPanel.setOpaque(false);
        chipPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        List<User> otherUsers = new ArrayList<>();
        for (User u : app.getUsersMap().values()) {
            if (!u.getId().equals(currentUser.getId())) {
                otherUsers.add(u);
            }
        }
        otherUsers.sort(Comparator.comparing(User::getId));
        for (User u : otherUsers) {
            RoundedButton chip = new RoundedButton(u.getUsername() + "  (ID " + u.getId() + ")", ACCENT_SOFTER, ACCENT_SOFT, ACCENT, 16);
            chip.setFont(FONT_SMALL);
            chip.setBorder(new EmptyBorder(6, 14, 6, 14));
            chip.addActionListener(e -> receiverField.setText(u.getId()));
            chipPanel.add(chip);
        }

        RoundedTextArea msgArea = new RoundedTextArea("Write something thoughtful...");
        msgArea.setRows(6);
        JPanel msgBox = new JPanel(new BorderLayout());
        msgBox.setOpaque(false);
        msgBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        msgBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 190));
        msgBox.add(msgArea, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setAlignmentX(Component.LEFT_ALIGNMENT);
        footer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        JLabel charCount = new JLabel("0 characters  •  Tip: Press Ctrl+Enter to send");
        charCount.setFont(FONT_SMALL);
        charCount.setForeground(TEXT_MUTED);

        msgArea.getTextArea().getDocument().addDocumentListener(new DocumentListener() {
            private void update() {
                int len = msgArea.getText().length();
                charCount.setText(len + (len == 1 ? " character" : " characters") + "  •  Tip: Press Ctrl+Enter to send");
            }
            public void insertUpdate(DocumentEvent e) { update(); }
            public void removeUpdate(DocumentEvent e) { update(); }
            public void changedUpdate(DocumentEvent e) { update(); }
        });

        JPanel btnGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnGroup.setOpaque(false);
        RoundedButton clearBtn = new RoundedButton("Clear", BG_INPUT, ACCENT_SOFT, TEXT_MUTED, 12);
        clearBtn.setPreferredSize(new Dimension(92, 40));
        clearBtn.addActionListener(e -> {
            receiverField.setText("");
            msgArea.setText("");
        });

        RoundedButton sendBtn = new RoundedButton("Send Message", ACCENT, ACCENT_DARK, Color.WHITE, 12);
        sendBtn.setIcon(new VectorIcon(IconType.SEND, 14, Color.WHITE));
        sendBtn.setIconTextGap(8);
        sendBtn.setPreferredSize(new Dimension(156, 40));

        Runnable doSend = () -> {
            String rid = receiverField.getText().trim();
            String text = msgArea.getText().trim();
            if (rid.isEmpty()) {
                showToast("Please enter a receiver ID.", ToastType.ERROR);
                return;
            }
            if (rid.equals(currentUser.getId())) {
                showToast("You cannot send a message to yourself.", ToastType.ERROR);
                return;
            }
            if (text.isEmpty()) {
                showToast("Message content cannot be empty.", ToastType.ERROR);
                return;
            }
            if (app.sendMessage(currentUser, rid, text)) {
                showToast("Message delivered to " + lookupUserLabel(rid) + "!", ToastType.SUCCESS);
                msgArea.setText("");
                navigate("SENT");
            } else {
                showToast("Receiver ID '" + rid + "' was not found.", ToastType.ERROR);
            }
        };

        sendBtn.addActionListener(e -> doSend.run());
        msgArea.getTextArea().addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.isControlDown() && e.getKeyCode() == KeyEvent.VK_ENTER) {
                    doSend.run();
                }
            }
        });

        btnGroup.add(clearBtn);
        btnGroup.add(sendBtn);
        footer.add(charCount, BorderLayout.WEST);
        footer.add(btnGroup, BorderLayout.EAST);

        card.add(title);
        card.add(Box.createVerticalStrut(4));
        card.add(hint);
        card.add(Box.createVerticalStrut(18));

        card.add(createInputLabel("Receiver ID"));
        card.add(Box.createVerticalStrut(6));
        card.add(receiverField);

        if (!otherUsers.isEmpty()) {
            card.add(Box.createVerticalStrut(12));
            card.add(createInputLabel("Quick Select"));
            card.add(Box.createVerticalStrut(6));
            card.add(chipPanel);
        }

        card.add(Box.createVerticalStrut(18));
        card.add(createInputLabel("Message"));
        card.add(Box.createVerticalStrut(6));
        card.add(msgBox);
        card.add(Box.createVerticalStrut(16));
        card.add(footer);

        body.add(card);
        return createCleanScroll(body);
    }

    // =====================================================================
    //  PAGE 3 : SENT MESSAGES (Violet Bubbles + Inline Undo Stack Action)
    // =====================================================================
    private JComponent buildSentPage() {
        VerticalPanel body = new VerticalPanel();

        List<Message> sent = currentUser.getSentLatestToOldest();

        RoundedPanel toolbar = new RoundedPanel(16, BG_CARD, true);
        toolbar.setLayout(new BorderLayout(12, 0));
        toolbar.setBorder(new EmptyBorder(14, 20, 14, 20));
        toolbar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setOpaque(false);
        left.add(createPill(sent.size() + " Sent", ACCENT_SOFT, ACCENT));
        JLabel note = new JLabel("Newest message sits at the top of the stack");
        note.setFont(FONT_SMALL);
        note.setForeground(TEXT_MUTED);
        left.add(note);

        RoundedButton undoBtn = new RoundedButton("Undo Last Sent", DANGER_BG, DANGER_HOVER, DANGER_TEXT, 12);
        undoBtn.setIcon(new VectorIcon(IconType.UNDO, 14, DANGER_TEXT));
        undoBtn.setIconTextGap(7);
        undoBtn.setPreferredSize(new Dimension(156, 36));
        undoBtn.setEnabled(!sent.isEmpty());
        undoBtn.addActionListener(e -> {
            Message undone = app.undoLastSentMessage(currentUser);
            if (undone == null) {
                showToast("No sent messages left to undo.", ToastType.INFO);
            } else {
                showToast("Undone last message to ID " + undone.getReceiverId() + ".", ToastType.SUCCESS);
                refreshCurrentPageSilently();
            }
        });

        toolbar.add(left, BorderLayout.WEST);
        toolbar.add(undoBtn, BorderLayout.EAST);

        body.add(toolbar);
        body.add(Box.createVerticalStrut(16));

        if (sent.isEmpty()) {
            RoundedPanel emptyCard = new RoundedPanel(20, BG_CARD, true);
            emptyCard.setCapHeightToPreferred(true);
            emptyCard.setBorder(new EmptyBorder(42, 24, 42, 24));
            emptyCard.setLayout(new BorderLayout());
            emptyCard.add(createEmptyState("No sent messages yet", "Send your first message and it will appear right here as a chat bubble.", IconType.OUTBOX), BorderLayout.CENTER);
            body.add(emptyCard);
        } else {
            for (int i = 0; i < sent.size(); i++) {
                body.add(createSentBubble(sent.get(i), i == 0));
                body.add(Box.createVerticalStrut(12));
            }
        }
        return createCleanScroll(body);
    }

    private JPanel createSentBubble(Message m, boolean isLatest) {
        String receiverName = lookupUserName(m.getReceiverId());
        RoundedPanel bubble = new RoundedPanel(18, BG_CARD, true);
        bubble.setCapHeightToPreferred(true);
        bubble.setAccentLeftBar(ACCENT);
        bubble.setLayout(new BorderLayout(14, 0));
        bubble.setBorder(new EmptyBorder(14, 20, 14, 18));

        AvatarCircle av = new AvatarCircle(receiverName, 40, ACCENT_LIGHT, ACCENT);
        JPanel avWrap = new JPanel(new BorderLayout());
        avWrap.setOpaque(false);
        avWrap.add(av, BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel headLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        headLeft.setOpaque(false);
        JLabel toLbl = new JLabel("To: " + receiverName);
        toLbl.setFont(FONT_BOLD);
        toLbl.setForeground(TEXT_DARK);
        headLeft.add(toLbl);
        headLeft.add(createPill("ID " + m.getReceiverId(), ACCENT_SOFTER, TEXT_MUTED));
        if (isLatest) {
            headLeft.add(createPill("LATEST", ACCENT_SOFT, ACCENT));
        }
        head.add(headLeft, BorderLayout.WEST);

        JTextArea msgText = createReadOnlyText(m.getContent(), TEXT_DARK);
        content.add(head);
        content.add(Box.createVerticalStrut(6));
        content.add(msgText);

        bubble.add(avWrap, BorderLayout.WEST);
        bubble.add(content, BorderLayout.CENTER);
        return bubble;
    }

    // =====================================================================
    //  PAGE 4 : INBOX (Sender Filter Chips + Bubbles + 1-Click Favorite)
    // =====================================================================
    private JComponent buildInboxPage() {
        VerticalPanel body = new VerticalPanel();

        List<Message> allReceived = currentUser.getInbox().getAllReceivedMessages();
        Set<Message> favSet = Collections.newSetFromMap(new IdentityHashMap<>());
        favSet.addAll(currentUser.getInbox().viewAllFavorites());

        Map<String, Integer> senderCounts = new LinkedHashMap<>();
        for (Message m : allReceived) {
            senderCounts.put(m.getSenderId(), senderCounts.getOrDefault(m.getSenderId(), 0) + 1);
        }

        RoundedPanel filterCard = new RoundedPanel(18, BG_CARD, true);
        filterCard.setCapHeightToPreferred(true);
        filterCard.setLayout(new BoxLayout(filterCard, BoxLayout.Y_AXIS));
        filterCard.setBorder(new EmptyBorder(16, 20, 16, 20));

        JPanel searchRow = new JPanel(new BorderLayout(10, 0));
        searchRow.setOpaque(false);
        searchRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        searchRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        RoundedTextField senderInput = new RoundedTextField("Filter by Sender ID...");
        if (inboxFilterSender != null) senderInput.setText(inboxFilterSender);

        JPanel sBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        sBtns.setOpaque(false);
        RoundedButton filterBtn = new RoundedButton("Filter", ACCENT, ACCENT_DARK, Color.WHITE, 12);
        filterBtn.setPreferredSize(new Dimension(90, 38));
        RoundedButton allBtn = new RoundedButton("Show All", BG_INPUT, ACCENT_SOFT, TEXT_MUTED, 12);
        allBtn.setPreferredSize(new Dimension(96, 38));

        Runnable applyFilter = () -> {
            String sid = senderInput.getText().trim();
            inboxFilterSender = sid.isEmpty() ? null : sid;
            refreshCurrentPageSilently();
        };
        filterBtn.addActionListener(e -> applyFilter.run());
        senderInput.addActionListener(e -> applyFilter.run());
        allBtn.addActionListener(e -> {
            inboxFilterSender = null;
            refreshCurrentPageSilently();
        });

        sBtns.add(filterBtn);
        sBtns.add(allBtn);
        searchRow.add(senderInput, BorderLayout.CENTER);
        searchRow.add(sBtns, BorderLayout.EAST);

        filterCard.add(searchRow);

        if (!senderCounts.isEmpty()) {
            filterCard.add(Box.createVerticalStrut(12));
            WrapPanel chips = new WrapPanel(8, 8);
            chips.setOpaque(false);
            chips.setAlignmentX(Component.LEFT_ALIGNMENT);

            boolean allActive = (inboxFilterSender == null);
            RoundedButton allChip = new RoundedButton(
                    "All (" + allReceived.size() + ")",
                    allActive ? ACCENT : ACCENT_SOFTER,
                    allActive ? ACCENT_DARK : ACCENT_SOFT,
                    allActive ? Color.WHITE : ACCENT, 16);
            allChip.setFont(FONT_SMALL);
            allChip.setBorder(new EmptyBorder(5, 13, 5, 13));
            allChip.addActionListener(e -> {
                inboxFilterSender = null;
                refreshCurrentPageSilently();
            });
            chips.add(allChip);

            for (Map.Entry<String, Integer> en : senderCounts.entrySet()) {
                final String sid = en.getKey();
                boolean active = sid.equals(inboxFilterSender);
                RoundedButton chip = new RoundedButton(
                        lookupUserName(sid) + " (" + en.getValue() + ")",
                        active ? ACCENT : ACCENT_SOFTER,
                        active ? ACCENT_DARK : ACCENT_SOFT,
                        active ? Color.WHITE : TEXT_DARK, 16);
                chip.setFont(FONT_SMALL);
                chip.setBorder(new EmptyBorder(5, 13, 5, 13));
                chip.addActionListener(e -> {
                    inboxFilterSender = sid;
                    refreshCurrentPageSilently();
                });
                chips.add(chip);
            }
            filterCard.add(chips);
        }

        body.add(filterCard);
        body.add(Box.createVerticalStrut(16));

        List<Message> displayed = (inboxFilterSender == null)
                ? allReceived
                : currentUser.getInbox().viewReceivedFromContent(inboxFilterSender);

        if (displayed.isEmpty()) {
            RoundedPanel emptyCard = new RoundedPanel(20, BG_CARD, true);
            emptyCard.setCapHeightToPreferred(true);
            emptyCard.setBorder(new EmptyBorder(42, 24, 42, 24));
            emptyCard.setLayout(new BorderLayout());
            String msg = (inboxFilterSender == null)
                    ? "Your inbox is empty"
                    : "No messages from ID '" + inboxFilterSender + "'";
            String sub = (inboxFilterSender == null)
                    ? "Incoming messages from other users will appear here."
                    : "Try selecting another sender chip or click Show All.";
            emptyCard.add(createEmptyState(msg, sub, IconType.INBOX), BorderLayout.CENTER);
            body.add(emptyCard);
        } else {
            for (Message m : displayed) {
                boolean isFav = favSet.contains(m);
                body.add(createReceivedBubble(m, isFav));
                body.add(Box.createVerticalStrut(12));
            }
        }
        return createCleanScroll(body);
    }

    private JPanel createReceivedBubble(Message m, boolean isFav) {
        String senderName = lookupUserName(m.getSenderId());
        RoundedPanel bubble = new RoundedPanel(18, BG_CARD, true);
        bubble.setCapHeightToPreferred(true);
        bubble.setAccentLeftBar(new Color(167, 139, 250));
        bubble.setLayout(new BorderLayout(14, 0));
        bubble.setBorder(new EmptyBorder(14, 20, 14, 18));

        AvatarCircle av = new AvatarCircle(senderName, 40, new Color(233, 213, 255), new Color(109, 40, 217));
        JPanel avWrap = new JPanel(new BorderLayout());
        avWrap.setOpaque(false);
        avWrap.add(av, BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel headLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        headLeft.setOpaque(false);
        JLabel fromLbl = new JLabel(senderName);
        fromLbl.setFont(FONT_BOLD);
        fromLbl.setForeground(TEXT_DARK);
        headLeft.add(fromLbl);
        headLeft.add(createPill("ID " + m.getSenderId(), ACCENT_SOFTER, TEXT_MUTED));

        JPanel headRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        headRight.setOpaque(false);

        RoundedButton replyBtn = new RoundedButton("Reply", ACCENT_SOFTER, ACCENT_SOFT, ACCENT, 10);
        replyBtn.setFont(FONT_SMALL);
        replyBtn.setPreferredSize(new Dimension(68, 30));
        replyBtn.addActionListener(e -> {
            prefillReceiverId = m.getSenderId();
            navigate("SEND");
        });

        RoundedButton favBtn = new RoundedButton(
                isFav ? "Favorited" : "Favorite",
                isFav ? GOLD_BG : BG_INPUT,
                GOLD_BG,
                isFav ? GOLD_TEXT : TEXT_MUTED, 10);
        favBtn.setIcon(new VectorIcon(isFav ? IconType.STAR_FILLED : IconType.STAR, 14, isFav ? GOLD_STAR : TEXT_MUTED));
        favBtn.setIconTextGap(6);
        favBtn.setFont(FONT_SMALL);
        favBtn.setPreferredSize(new Dimension(112, 30));
        favBtn.addActionListener(e -> {
            if (currentUser.getInbox().addTOFavorites(m)) {
                showToast("Added message to Favorites (FIFO queue)!", ToastType.SUCCESS);
                refreshCurrentPageSilently();
            } else {
                showToast("This message is already in Favorites.", ToastType.INFO);
            }
        });

        headRight.add(replyBtn);
        headRight.add(favBtn);
        head.add(headLeft, BorderLayout.WEST);
        head.add(headRight, BorderLayout.EAST);

        JTextArea msgText = createReadOnlyText(m.getContent(), TEXT_DARK);
        content.add(head);
        content.add(Box.createVerticalStrut(6));
        content.add(msgText);

        bubble.add(avWrap, BorderLayout.WEST);
        bubble.add(content, BorderLayout.CENTER);
        return bubble;
    }

    // =====================================================================
    //  PAGE 5 : CONTACTS (Add + Suggestions + Live Search + Sorted Cards)
    // =====================================================================
    private JComponent buildContactsPage() {
        VerticalPanel body = new VerticalPanel();

        List<Contact> sorted = currentUser.getContacts().displaySortedContacts();
        Set<String> existingIds = new HashSet<>();
        int maxCount = 1;
        for (Contact c : sorted) {
            existingIds.add(c.getID());
            if (c.getMessageCount() > maxCount) maxCount = c.getMessageCount();
        }

        Set<String> suggestedIds = new LinkedHashSet<>();
        for (Message m : currentUser.getInbox().getAllReceivedMessages()) {
            if (!existingIds.contains(m.getSenderId())) {
                suggestedIds.add(m.getSenderId());
            }
        }

        RoundedPanel addCard = new RoundedPanel(18, BG_CARD, true);
        addCard.setCapHeightToPreferred(true);
        addCard.setLayout(new BoxLayout(addCard, BoxLayout.Y_AXIS));
        addCard.setBorder(new EmptyBorder(18, 22, 18, 22));

        JLabel addTitle = new JLabel("Add a Contact");
        addTitle.setFont(FONT_SECTION);
        addTitle.setForeground(TEXT_DARK);
        addTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel addHint = new JLabel("You can only add someone who has already sent you a message.");
        addHint.setFont(FONT_SMALL);
        addHint.setForeground(TEXT_MUTED);
        addHint.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel addRow = new JPanel(new BorderLayout(10, 0));
        addRow.setOpaque(false);
        addRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        addRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        RoundedTextField addField = new RoundedTextField("Enter Contact ID to add...");
        RoundedButton addBtn = new RoundedButton("Add Contact", ACCENT, ACCENT_DARK, Color.WHITE, 12);
        addBtn.setPreferredSize(new Dimension(134, 40));

        Runnable handleAdd = () -> {
            String cid = addField.getText().trim();
            if (cid.isEmpty()) {
                showToast("Enter a Contact ID first.", ToastType.ERROR);
                return;
            }
            if (app.addContact(currentUser, cid)) {
                showToast(lookupUserName(cid) + " added to Contacts!", ToastType.SUCCESS);
                refreshCurrentPageSilently();
            } else {
                showToast("Cannot add: user doesn't exist, already added, or never messaged you.", ToastType.ERROR);
            }
        };
        addBtn.addActionListener(e -> handleAdd.run());
        addField.addActionListener(e -> handleAdd.run());

        addRow.add(addField, BorderLayout.CENTER);
        addRow.add(addBtn, BorderLayout.EAST);

        addCard.add(addTitle);
        addCard.add(Box.createVerticalStrut(3));
        addCard.add(addHint);
        addCard.add(Box.createVerticalStrut(12));
        addCard.add(addRow);

        if (!suggestedIds.isEmpty()) {
            addCard.add(Box.createVerticalStrut(12));
            WrapPanel sugPanel = new WrapPanel(8, 8);
            sugPanel.setOpaque(false);
            sugPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
            JLabel sugLabel = new JLabel("Suggested: ");
            sugLabel.setFont(FONT_SMALL);
            sugLabel.setForeground(TEXT_MUTED);
            sugPanel.add(sugLabel);
            for (final String sid : suggestedIds) {
                RoundedButton chip = new RoundedButton("+ " + lookupUserName(sid) + " (ID " + sid + ")", ACCENT_SOFTER, ACCENT_SOFT, ACCENT, 16);
                chip.setFont(FONT_SMALL);
                chip.setBorder(new EmptyBorder(5, 12, 5, 12));
                chip.addActionListener(e -> {
                    if (app.addContact(currentUser, sid)) {
                        showToast(lookupUserName(sid) + " added to Contacts!", ToastType.SUCCESS);
                        refreshCurrentPageSilently();
                    }
                });
                sugPanel.add(chip);
            }
            addCard.add(sugPanel);
        }

        RoundedPanel searchBar = new RoundedPanel(16, BG_CARD, true);
        searchBar.setLayout(new BorderLayout(10, 0));
        searchBar.setBorder(new EmptyBorder(12, 18, 12, 18));
        searchBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));

        RoundedTextField searchField = new RoundedTextField("Search contacts by ID or username...");
        searchField.setText(contactSearchQuery);

        JPanel srBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        srBtns.setOpaque(false);
        RoundedButton searchBtn = new RoundedButton("Search ID", ACCENT_SOFT, new Color(221, 214, 254), ACCENT, 12);
        searchBtn.setIcon(new VectorIcon(IconType.SEARCH, 14, ACCENT));
        searchBtn.setIconTextGap(6);
        searchBtn.setPreferredSize(new Dimension(118, 36));
        RoundedButton clearSearch = new RoundedButton("Reset", BG_INPUT, ACCENT_SOFT, TEXT_MUTED, 12);
        clearSearch.setPreferredSize(new Dimension(74, 36));

        searchBtn.addActionListener(e -> {
            String q = searchField.getText().trim();
            contactSearchQuery = q;
            if (!q.isEmpty()) {
                Contact found = currentUser.getContacts().searchContact(q);
                if (found != null) {
                    showToast("Found: " + found.getUsername() + " (" + found.getMessageCount() + " msgs)", ToastType.SUCCESS);
                } else {
                    showToast("No contact found with exact ID '" + q + "'.", ToastType.INFO);
                }
            }
            refreshCurrentPageSilently();
        });
        searchField.addActionListener(e -> searchBtn.doClick());
        clearSearch.addActionListener(e -> {
            contactSearchQuery = "";
            refreshCurrentPageSilently();
        });

        srBtns.add(searchBtn);
        srBtns.add(clearSearch);
        searchBar.add(searchField, BorderLayout.CENTER);
        searchBar.add(srBtns, BorderLayout.EAST);

        body.add(addCard);
        body.add(Box.createVerticalStrut(14));
        body.add(searchBar);
        body.add(Box.createVerticalStrut(16));

        List<Contact> filtered = new ArrayList<>();
        String qLower = contactSearchQuery.trim().toLowerCase();
        for (Contact c : sorted) {
            if (qLower.isEmpty()
                    || c.getID().toLowerCase().contains(qLower)
                    || c.getUsername().toLowerCase().contains(qLower)) {
                filtered.add(c);
            }
        }

        if (filtered.isEmpty()) {
            RoundedPanel emptyCard = new RoundedPanel(20, BG_CARD, true);
            emptyCard.setCapHeightToPreferred(true);
            emptyCard.setBorder(new EmptyBorder(40, 24, 40, 24));
            emptyCard.setLayout(new BorderLayout());
            String t = sorted.isEmpty() ? "No contacts yet" : "No matching contacts";
            String s = sorted.isEmpty() ? "Add users who have messaged you to see them ranked here." : "Click Reset to show all sorted contacts.";
            emptyCard.add(createEmptyState(t, s, IconType.CONTACTS), BorderLayout.CENTER);
            body.add(emptyCard);
        } else {
            for (int i = 0; i < filtered.size(); i++) {
                body.add(createContactCard(filtered.get(i), i + 1, maxCount));
                body.add(Box.createVerticalStrut(12));
            }
        }
        return createCleanScroll(body);
    }

    private JPanel createContactCard(Contact c, int rank, int maxCount) {
        RoundedPanel card = new RoundedPanel(18, BG_CARD, true);
        card.setLayout(new BorderLayout(16, 0));
        card.setBorder(new EmptyBorder(16, 20, 16, 20));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        left.setOpaque(false);
        JLabel rankLbl = new JLabel("#" + rank);
        rankLbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        rankLbl.setForeground(rank == 1 ? ACCENT : TEXT_MUTED);
        rankLbl.setPreferredSize(new Dimension(28, 30));
        left.add(rankLbl);
        left.add(new AvatarCircle(c.getUsername(), 44, ACCENT_LIGHT, ACCENT));

        JPanel mid = new JPanel();
        mid.setOpaque(false);
        mid.setLayout(new BoxLayout(mid, BoxLayout.Y_AXIS));

        JPanel nameRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        nameRow.setOpaque(false);
        nameRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel nameLbl = new JLabel(c.getUsername());
        nameLbl.setFont(new Font("Segoe UI", Font.BOLD, 15));
        nameLbl.setForeground(TEXT_DARK);
        nameRow.add(nameLbl);
        nameRow.add(createPill("ID " + c.getID(), ACCENT_SOFTER, TEXT_MUTED));
        nameRow.add(createPill(c.getMessageCount() + (c.getMessageCount() == 1 ? " msg" : " msgs"), ACCENT_SOFT, ACCENT));

        double ratio = Math.max(0.08, (double) c.getMessageCount() / Math.max(1, maxCount));
        MiniProgressBar bar = new MiniProgressBar(ratio, ACCENT, ACCENT_SOFT);
        bar.setAlignmentX(Component.LEFT_ALIGNMENT);
        bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 7));

        mid.add(nameRow);
        mid.add(Box.createVerticalStrut(8));
        mid.add(bar);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        right.setOpaque(false);

        RoundedButton msgBtn = new RoundedButton("Message", ACCENT_SOFTER, ACCENT_SOFT, ACCENT, 10);
        msgBtn.setFont(FONT_SMALL);
        msgBtn.setPreferredSize(new Dimension(92, 34));
        msgBtn.addActionListener(e -> {
            prefillReceiverId = c.getID();
            navigate("SEND");
        });

        RoundedButton removeBtn = new RoundedButton("Remove", DANGER_BG, DANGER_HOVER, DANGER_TEXT, 10);
        removeBtn.setIcon(new VectorIcon(IconType.TRASH, 13, DANGER_TEXT));
        removeBtn.setIconTextGap(5);
        removeBtn.setFont(FONT_SMALL);
        removeBtn.setPreferredSize(new Dimension(98, 34));
        removeBtn.addActionListener(e -> {
            if (currentUser.getContacts().removeContact(c.getID())) {
                showToast("Removed " + c.getUsername() + " (messages preserved).", ToastType.INFO);
                refreshCurrentPageSilently();
            }
        });

        right.add(msgBtn);
        right.add(removeBtn);

        card.add(left, BorderLayout.WEST);
        card.add(mid, BorderLayout.CENTER);
        card.add(right, BorderLayout.EAST);
        return card;
    }

    // =====================================================================
    //  PAGE 6 : FAVORITES (Visual FIFO Queue)
    // =====================================================================
    private JComponent buildFavoritesPage() {
        VerticalPanel body = new VerticalPanel();

        List<Message> favs = currentUser.getInbox().viewAllFavorites();

        RoundedPanel toolbar = new RoundedPanel(16, BG_CARD, true);
        toolbar.setLayout(new BorderLayout(12, 0));
        toolbar.setBorder(new EmptyBorder(14, 20, 14, 20));
        toolbar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setOpaque(false);
        left.add(createPill("FIFO QUEUE", GOLD_BG, GOLD_TEXT));
        JLabel note = new JLabel(favs.size() + " saved  •  Oldest favorite sits at #1 and is removed first");
        note.setFont(FONT_SMALL);
        note.setForeground(TEXT_MUTED);
        left.add(note);

        RoundedButton removeOldestBtn = new RoundedButton("Remove Oldest", DANGER_BG, DANGER_HOVER, DANGER_TEXT, 12);
        removeOldestBtn.setIcon(new VectorIcon(IconType.TRASH, 14, DANGER_TEXT));
        removeOldestBtn.setIconTextGap(7);
        removeOldestBtn.setPreferredSize(new Dimension(156, 36));
        removeOldestBtn.setEnabled(!favs.isEmpty());
        removeOldestBtn.addActionListener(e -> {
            Message removed = currentUser.getInbox().removeOldestFavorite();
            if (removed == null) {
                showToast("No favorites to remove.", ToastType.INFO);
            } else {
                showToast("Removed oldest favorite from ID " + removed.getSenderId() + ".", ToastType.SUCCESS);
                refreshCurrentPageSilently();
            }
        });

        toolbar.add(left, BorderLayout.WEST);
        toolbar.add(removeOldestBtn, BorderLayout.EAST);

        body.add(toolbar);
        body.add(Box.createVerticalStrut(16));

        if (favs.isEmpty()) {
            RoundedPanel emptyCard = new RoundedPanel(20, BG_CARD, true);
            emptyCard.setCapHeightToPreferred(true);
            emptyCard.setBorder(new EmptyBorder(42, 24, 42, 24));
            emptyCard.setLayout(new BorderLayout());
            emptyCard.add(createEmptyState("No favorite messages yet", "Open your Inbox and click Favorite on any received message to save it here.", IconType.STAR), BorderLayout.CENTER);
            body.add(emptyCard);
        } else {
            for (int i = 0; i < favs.size(); i++) {
                Message m = favs.get(i);
                String senderName = lookupUserName(m.getSenderId());
                boolean isOldest = (i == 0);

                RoundedPanel card = new RoundedPanel(18, BG_CARD, true);
                card.setCapHeightToPreferred(true);
                card.setAccentLeftBar(isOldest ? GOLD_STAR : ACCENT_LIGHT);
                card.setLayout(new BorderLayout(14, 0));
                card.setBorder(new EmptyBorder(14, 20, 14, 18));

                JPanel leftWrap = new JPanel(new BorderLayout());
                leftWrap.setOpaque(false);
                leftWrap.add(createPill("#" + (i + 1), isOldest ? GOLD_BG : ACCENT_SOFT, isOldest ? GOLD_TEXT : ACCENT), BorderLayout.NORTH);

                JPanel content = new JPanel();
                content.setOpaque(false);
                content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

                JPanel head = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
                head.setOpaque(false);
                head.setAlignmentX(Component.LEFT_ALIGNMENT);
                JLabel fromLbl = new JLabel("From: " + senderName);
                fromLbl.setFont(FONT_BOLD);
                fromLbl.setForeground(TEXT_DARK);
                head.add(fromLbl);
                head.add(createPill("ID " + m.getSenderId(), ACCENT_SOFTER, TEXT_MUTED));
                if (isOldest) {
                    head.add(createPill("OLDEST • NEXT OUT", GOLD_BG, GOLD_TEXT));
                }

                JTextArea text = createReadOnlyText(m.getContent(), TEXT_DARK);
                content.add(head);
                content.add(Box.createVerticalStrut(6));
                content.add(text);

                JPanel starWrap = new JPanel(new BorderLayout());
                starWrap.setOpaque(false);
                starWrap.add(new VectorIcon(IconType.STAR_FILLED, 20, isOldest ? GOLD_STAR : ACCENT_LIGHT), BorderLayout.NORTH);

                card.add(leftWrap, BorderLayout.WEST);
                card.add(content, BorderLayout.CENTER);
                card.add(starWrap, BorderLayout.EAST);

                body.add(card);
                body.add(Box.createVerticalStrut(12));
            }
        }
        return createCleanScroll(body);
    }

    // =====================================================================
    //  SMALL UI FACTORIES & LOOKUP HELPERS
    // =====================================================================
    private String lookupUserName(String id) {
        User u = app.getUsersMap().get(id);
        return u != null ? u.getUsername() : "User " + id;
    }

    private String lookupUserLabel(String id) {
        User u = app.getUsersMap().get(id);
        return u != null ? u.getUsername() + " (ID " + id + ")" : "ID " + id;
    }

    private JLabel createNavHeader(String title) {
        JLabel l = new JLabel(title);
        l.setFont(FONT_BADGE);
        l.setForeground(new Color(181, 165, 224));
        l.setBorder(new EmptyBorder(0, 12, 2, 0));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JLabel createInputLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_BOLD);
        l.setForeground(TEXT_DARK);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JLabel createPill(String text, Color bg, Color fg) {
        return new PillLabel(text, bg, fg);
    }

    private JTextArea createReadOnlyText(String text, Color fg) {
        JTextArea area = new JTextArea(text);
        area.setEditable(false);
        area.setOpaque(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(FONT_BODY_LG);
        area.setForeground(fg);
        area.setBorder(new EmptyBorder(2, 0, 2, 0));
        area.setAlignmentX(Component.LEFT_ALIGNMENT);
        return area;
    }

    private JPanel createEmptyState(String title, String subtitle, IconType icon) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(18, 12, 18, 12));

        RoundedPanel circle = new RoundedPanel(28, ACCENT_SOFT, false);
        circle.setPreferredSize(new Dimension(56, 56));
        circle.setMaximumSize(new Dimension(56, 56));
        circle.setLayout(new GridBagLayout());
        circle.setAlignmentX(Component.CENTER_ALIGNMENT);
        circle.add(new VectorIcon(icon, 24, ACCENT));

        JLabel t = new JLabel(title);
        t.setFont(new Font("Segoe UI", Font.BOLD, 16));
        t.setForeground(TEXT_DARK);
        t.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel s = new JLabel(subtitle);
        s.setFont(FONT_BODY);
        s.setForeground(TEXT_MUTED);
        s.setAlignmentX(Component.CENTER_ALIGNMENT);

        p.add(circle);
        p.add(Box.createVerticalStrut(12));
        p.add(t);
        p.add(Box.createVerticalStrut(4));
        p.add(s);
        return p;
    }

    private JScrollPane createCleanScroll(JComponent view) {
        JScrollPane sp = new JScrollPane(view);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.setBorder(null);
        sp.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        sp.getVerticalScrollBar().setUnitIncrement(18);
        sp.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        sp.getVerticalScrollBar().setPreferredSize(new Dimension(8, 0));
        sp.getVerticalScrollBar().setOpaque(false);
        return sp;
    }

    private static Color blend(Color a, Color b, float t) {
        t = Math.max(0f, Math.min(1f, t));
        int r = (int) (a.getRed() + (b.getRed() - a.getRed()) * t);
        int g = (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * t);
        int bl = (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * t);
        int al = (int) (a.getAlpha() + (b.getAlpha() - a.getAlpha()) * t);
        return new Color(r, g, bl, al);
    }

    // =====================================================================
    //  CUSTOM MODERN SWING COMPONENTS (Graphics2D + Smooth Animations)
    // =====================================================================

    private enum ToastType { SUCCESS, ERROR, INFO }

    private static class ToastBanner extends JPanel {
        private float alpha = 0f;
        private String message = "";
        private ToastType type = ToastType.INFO;
        private javax.swing.Timer animTimer;
        private javax.swing.Timer holdTimer;

        public ToastBanner() {
            setOpaque(false);
            setBorder(new EmptyBorder(12, 18, 12, 18));
        }

        public void showMessage(String msg, ToastType type) {
            this.message = msg;
            this.type = type;
            stopTimers();
            alpha = 0f;
            setVisible(true);
            repaint();

            animTimer = new javax.swing.Timer(16, e -> {
                alpha += 0.14f;
                if (alpha >= 1f) {
                    alpha = 1f;
                    animTimer.stop();
                    holdTimer = new javax.swing.Timer(2600, ev -> fadeOut());
                    holdTimer.setRepeats(false);
                    holdTimer.start();
                }
                repaint();
            });
            animTimer.start();
        }

        private void fadeOut() {
            if (animTimer != null) animTimer.stop();
            animTimer = new javax.swing.Timer(16, e -> {
                alpha -= 0.08f;
                if (alpha <= 0f) {
                    alpha = 0f;
                    animTimer.stop();
                    setVisible(false);
                }
                repaint();
            });
            animTimer.start();
        }

        private void stopTimers() {
            if (animTimer != null) animTimer.stop();
            if (holdTimer != null) holdTimer.stop();
        }

        @Override
        public Dimension getPreferredSize() {
            FontMetrics fm = getFontMetrics(FONT_BOLD);
            int w = fm.stringWidth(message) + 64;
            return new Dimension(Math.max(240, Math.min(w, 440)), 48);
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (alpha <= 0f) return;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setComposite(AlphaComposite.SrcOver.derive(alpha));

            Color bg, icColor;
            IconType icon;
            if (type == ToastType.SUCCESS) {
                bg = new Color(36, 22, 60); icColor = new Color(134, 239, 172); icon = IconType.CHECK_CIRCLE;
            } else if (type == ToastType.ERROR) {
                bg = new Color(159, 18, 57); icColor = new Color(253, 186, 198); icon = IconType.INFO_CIRCLE;
            } else {
                bg = new Color(76, 46, 128); icColor = new Color(216, 180, 254); icon = IconType.INFO_CIRCLE;
            }

            int w = getWidth(), h = getHeight();
            g2.setColor(new Color(30, 15, 50, 45));
            g2.fillRoundRect(2, 4, w - 4, h - 4, 16, 16);
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, w - 2, h - 4, 16, 16);

            drawVectorIcon(g2, icon, 14, (h - 20) / 2 - 1, 18, icColor);

            g2.setFont(FONT_BOLD);
            g2.setColor(Color.WHITE);
            FontMetrics fm = g2.getFontMetrics();
            int ty = (h - 4 - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(message, 40, ty);
            g2.dispose();
        }
    }

    private static class FadePanel extends JPanel {
        private float veilAlpha = 0f;
        private Color baseColor = BG_TOP;
        private javax.swing.Timer fadeTimer;

        public FadePanel() {
            setLayout(new BorderLayout());
            setOpaque(false);
        }

        public void setFadeBaseColor(Color c) {
            this.baseColor = c;
        }

        public void showView(JComponent comp) {
            removeAll();
            add(comp, BorderLayout.CENTER);
            revalidate();

            if (fadeTimer != null) fadeTimer.stop();
            veilAlpha = 0.65f;
            repaint();
            fadeTimer = new javax.swing.Timer(16, e -> {
                veilAlpha -= 0.09f;
                if (veilAlpha <= 0f) {
                    veilAlpha = 0f;
                    fadeTimer.stop();
                }
                repaint();
            });
            fadeTimer.start();
        }

        @Override
        public void paint(Graphics g) {
            super.paint(g);
            if (veilAlpha > 0f) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setComposite(AlphaComposite.SrcOver.derive(veilAlpha));
                g2.setColor(baseColor);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        }
    }

    private static class AtmosphericPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            g2.setPaint(new GradientPaint(0, 0, new Color(249, 246, 255), w, h, new Color(231, 221, 250)));
            g2.fillRect(0, 0, w, h);

            g2.setColor(new Color(196, 181, 253, 85));
            g2.fillOval(-110, -110, 380, 380);
            g2.setColor(new Color(244, 194, 227, 70));
            g2.fillOval(w - 290, h - 260, 420, 420);
            g2.setColor(new Color(167, 139, 250, 45));
            g2.fillOval(w - 220, -60, 260, 260);
            g2.dispose();
        }
    }

    private static class GradientPanel extends JPanel {
        private final Color c1, c2;
        public GradientPanel(Color c1, Color c2) { this.c1 = c1; this.c2 = c2; }
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setPaint(new GradientPaint(0, 0, c1, 0, getHeight(), c2));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
        }
    }

    private static class GradientRoundedPanel extends JPanel {
        private final int radius;
        private final Color c1, c2;
        private final boolean roundLeft, orbs;
        public GradientRoundedPanel(int radius, Color c1, Color c2, boolean roundLeft, boolean orbs) {
            this.radius = radius; this.c1 = c1; this.c2 = c2; this.roundLeft = roundLeft; this.orbs = orbs;
            setOpaque(false);
        }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            Shape clip = roundLeft && !orbs
                    ? createLeftRoundedShape(w, h, radius)
                    : new RoundRectangle2D.Float(0, 0, w, h, radius, radius);
            g2.setClip(clip);
            g2.setPaint(new GradientPaint(0, 0, c1, w, h, c2));
            g2.fillRect(0, 0, w, h);

            g2.setColor(new Color(255, 255, 255, 28));
            g2.fillOval(w - 140, -60, 210, 210);
            g2.fillOval(-50, h - 100, 180, 180);
            g2.dispose();
            super.paintComponent(g);
        }
        private Shape createLeftRoundedShape(int w, int h, int r) {
            Area a = new Area(new RoundRectangle2D.Float(0, 0, w, h, r, r));
            a.add(new Area(new Rectangle2D.Float(w - r, 0, r, h)));
            return a;
        }
    }

    private static class RoundedPanel extends JPanel {
        private final int radius;
        private Color fillColor;
        private Color strokeColor = BORDER_SOFT;
        private final boolean shadow;
        private Color accentLeftBar = null;
        private boolean capHeightToPreferred = false;

        public RoundedPanel(int radius, Color fill, boolean shadow) {
            this.radius = radius; this.fillColor = fill; this.shadow = shadow;
            setOpaque(false);
        }

        public void setFillColor(Color c) { this.fillColor = c; repaint(); }
        public void setStrokeColor(Color c) { this.strokeColor = c; repaint(); }
        public void setAccentLeftBar(Color c) { this.accentLeftBar = c; repaint(); }
        public void setCapHeightToPreferred(boolean v) { this.capHeightToPreferred = v; }

        @Override
        public Dimension getMaximumSize() {
            if (capHeightToPreferred) {
                return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
            }
            return super.getMaximumSize();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            int s = shadow ? 4 : 0;

            if (shadow) {
                g2.setColor(SHADOW_COLOR);
                g2.fillRoundRect(1, 3, w - 2, h - 3, radius, radius);
            }

            g2.setColor(fillColor);
            g2.fillRoundRect(0, 0, w - 1, h - s, radius, radius);

            if (shadow) {
                g2.setColor(strokeColor);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, w - 2, h - s - 1, radius, radius);
            }

            if (accentLeftBar != null) {
                Shape oldClip = g2.getClip();
                g2.setClip(new RoundRectangle2D.Float(0, 0, w - 1, h - s, radius, radius));
                g2.setColor(accentLeftBar);
                g2.fillRect(0, 0, 5, h - s);
                g2.setClip(oldClip);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class RoundedButton extends JButton {
        private final Color baseBg, hoverBg, fg;
        private Color strokeColor = null;
        private final int radius;
        private float hoverProgress = 0f;
        private javax.swing.Timer anim;

        public RoundedButton(String text, Color baseBg, Color hoverBg, Color fg, int radius) {
            super(text);
            this.baseBg = baseBg; this.hoverBg = hoverBg; this.fg = fg; this.radius = radius;
            setFont(FONT_BOLD);
            setForeground(fg);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { animateTo(1f); }
                @Override public void mouseExited(MouseEvent e)  { animateTo(0f); }
            });
        }

        public void setStrokeColor(Color c) { this.strokeColor = c; repaint(); }

        @Override
        public void setEnabled(boolean b) {
            super.setEnabled(b);
            setForeground(b ? fg : TEXT_MUTED);
            if (!b) hoverProgress = 0f;
            repaint();
        }

        private void animateTo(float target) {
            if (!isEnabled()) return;
            if (anim != null) anim.stop();
            anim = new javax.swing.Timer(15, e -> {
                hoverProgress += (target - hoverProgress) * 0.35f;
                if (Math.abs(target - hoverProgress) < 0.03f) {
                    hoverProgress = target;
                    anim.stop();
                }
                repaint();
            });
            anim.start();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color cur = isEnabled() ? blend(baseBg, hoverBg, hoverProgress) : new Color(235, 231, 243);
            g2.setColor(cur);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            if (strokeColor != null) {
                g2.setColor(strokeColor);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class NavButton extends JButton {
        private final IconType iconType;
        private boolean active = false;
        private float hoverProgress = 0f;
        private javax.swing.Timer anim;
        private Color textColor = new Color(233, 226, 250);
        private Color hoverBg = new Color(255, 255, 255, 26);

        public NavButton(String text, IconType iconType) {
            super(text);
            this.iconType = iconType;
            setFont(FONT_BODY_LG);
            setForeground(textColor);
            setHorizontalAlignment(SwingConstants.LEFT);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(10, 42, 10, 12));
            setMaximumSize(new Dimension(220, 42));
            setPreferredSize(new Dimension(220, 42));
            setAlignmentX(Component.LEFT_ALIGNMENT);

            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { animateTo(1f); }
                @Override public void mouseExited(MouseEvent e)  { animateTo(0f); }
            });
        }

        public void setActive(boolean a) {
            this.active = a;
            setFont(a ? FONT_BOLD : FONT_BODY_LG);
            setForeground(a ? Color.WHITE : textColor);
            repaint();
        }

        public void setTextColor(Color c) {
            this.textColor = c;
            setForeground(active ? Color.WHITE : textColor);
            repaint();
        }

        public void setHoverBg(Color c) { this.hoverBg = c; repaint(); }

        private void animateTo(float target) {
            if (anim != null) anim.stop();
            anim = new javax.swing.Timer(15, e -> {
                hoverProgress += (target - hoverProgress) * 0.3f;
                if (Math.abs(target - hoverProgress) < 0.03f) {
                    hoverProgress = target;
                    anim.stop();
                }
                repaint();
            });
            anim.start();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();

            if (active) {
                g2.setPaint(new GradientPaint(0, 0, new Color(124, 58, 237), w, 0, new Color(147, 94, 246)));
                g2.fillRoundRect(0, 0, w, h, 12, 12);
            } else if (hoverProgress > 0.01f) {
                int al = (int) (hoverBg.getAlpha() * hoverProgress);
                g2.setColor(new Color(hoverBg.getRed(), hoverBg.getGreen(), hoverBg.getBlue(), al));
                g2.fillRoundRect(0, 0, w, h, 12, 12);
            }

            drawVectorIcon(g2, iconType, 14, (h - 17) / 2, 17, active ? Color.WHITE : textColor);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class SegmentedToggle extends JPanel {
        private final String leftText, rightText;
        private int selectedIndex = 0;
        private float thumbPos = 0f;
        private javax.swing.Timer slideTimer;
        private java.util.function.IntConsumer onChange;

        public SegmentedToggle(String leftText, String rightText) {
            this.leftText = leftText; this.rightText = rightText;
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(360, 42));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) {
                    int idx = e.getX() < getWidth() / 2 ? 0 : 1;
                    if (idx != selectedIndex) selectIndex(idx);
                }
            });
        }

        public void setOnChange(java.util.function.IntConsumer cb) { this.onChange = cb; }

        public void selectIndex(int idx) {
            this.selectedIndex = idx;
            if (slideTimer != null) slideTimer.stop();
            slideTimer = new javax.swing.Timer(14, e -> {
                float target = selectedIndex;
                thumbPos += (target - thumbPos) * 0.35f;
                if (Math.abs(target - thumbPos) < 0.02f) {
                    thumbPos = target;
                    slideTimer.stop();
                }
                repaint();
            });
            slideTimer.start();
            if (onChange != null) onChange.accept(idx);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            g2.setColor(BG_INPUT);
            g2.fillRoundRect(0, 0, w, h, 14, 14);

            int pad = 4;
            int half = (w - pad * 2) / 2;
            int tx = pad + (int) (thumbPos * half);
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(tx, pad, half, h - pad * 2, 11, 11);
            g2.setColor(BORDER_SOFT);
            g2.drawRoundRect(tx, pad, half - 1, h - pad * 2 - 1, 11, 11);

            g2.setFont(FONT_BOLD);
            FontMetrics fm = g2.getFontMetrics();
            int y = (h - fm.getHeight()) / 2 + fm.getAscent();

            g2.setColor(selectedIndex == 0 ? ACCENT : TEXT_MUTED);
            g2.drawString(leftText, pad + (half - fm.stringWidth(leftText)) / 2, y);
            g2.setColor(selectedIndex == 1 ? ACCENT : TEXT_MUTED);
            g2.drawString(rightText, pad + half + (half - fm.stringWidth(rightText)) / 2, y);
            g2.dispose();
        }
    }

    private static class RoundedTextField extends JTextField {
        private final String placeholder;
        private boolean focused = false;

        public RoundedTextField(String placeholder) {
            this.placeholder = placeholder;
            setOpaque(false);
            setFont(FONT_BODY_LG);
            setForeground(TEXT_DARK);
            setCaretColor(ACCENT);
            setBorder(new EmptyBorder(8, 14, 8, 14));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            setPreferredSize(new Dimension(260, 42));
            setAlignmentX(Component.LEFT_ALIGNMENT);
            addFocusListener(new FocusAdapter() {
                @Override public void focusGained(FocusEvent e) { focused = true; repaint(); }
                @Override public void focusLost(FocusEvent e)   { focused = false; repaint(); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(focused ? Color.WHITE : BG_INPUT);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            g2.setColor(focused ? ACCENT : BORDER_SOFT);
            g2.setStroke(new BasicStroke(focused ? 1.8f : 1f));
            g2.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 12, 12);
            g2.dispose();
            super.paintComponent(g);

            if (getText().isEmpty() && !focused) {
                Graphics2D gp = (Graphics2D) g.create();
                gp.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                gp.setFont(FONT_BODY);
                gp.setColor(new Color(156, 145, 178));
                FontMetrics fm = gp.getFontMetrics();
                gp.drawString(placeholder, 14, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
                gp.dispose();
            }
        }
    }

    private static class RoundedPasswordField extends JPasswordField {
        private final String placeholder;
        private boolean focused = false;

        public RoundedPasswordField(String placeholder) {
            this.placeholder = placeholder;
            setOpaque(false);
            setFont(FONT_BODY_LG);
            setForeground(TEXT_DARK);
            setCaretColor(ACCENT);
            setBorder(new EmptyBorder(8, 14, 8, 14));
            setPreferredSize(new Dimension(200, 42));
            addFocusListener(new FocusAdapter() {
                @Override public void focusGained(FocusEvent e) { focused = true; repaint(); }
                @Override public void focusLost(FocusEvent e)   { focused = false; repaint(); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(focused ? Color.WHITE : BG_INPUT);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            g2.setColor(focused ? ACCENT : BORDER_SOFT);
            g2.setStroke(new BasicStroke(focused ? 1.8f : 1f));
            g2.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 12, 12);
            g2.dispose();
            super.paintComponent(g);

            if (getPassword().length == 0 && !focused) {
                Graphics2D gp = (Graphics2D) g.create();
                gp.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                gp.setFont(FONT_BODY);
                gp.setColor(new Color(156, 145, 178));
                FontMetrics fm = gp.getFontMetrics();
                gp.drawString(placeholder, 14, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
                gp.dispose();
            }
        }
    }

    private static class RoundedTextArea extends JPanel {
        private final JTextArea area;
        private boolean focused = false;

        public RoundedTextArea(String placeholder) {
            setOpaque(false);
            setLayout(new BorderLayout());
            setBorder(new EmptyBorder(12, 14, 12, 14));

            area = new JTextArea() {
                @Override protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    if (getText().isEmpty() && !focused) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                        g2.setFont(FONT_BODY_LG);
                        g2.setColor(new Color(156, 145, 178));
                        g2.drawString(placeholder, 2, g2.getFontMetrics().getAscent() + 1);
                        g2.dispose();
                    }
                }
            };
            area.setOpaque(false);
            area.setLineWrap(true);
            area.setWrapStyleWord(true);
            area.setFont(FONT_BODY_LG);
            area.setForeground(TEXT_DARK);
            area.setCaretColor(ACCENT);
            area.addFocusListener(new FocusAdapter() {
                @Override public void focusGained(FocusEvent e) { focused = true; repaint(); area.repaint(); }
                @Override public void focusLost(FocusEvent e)   { focused = false; repaint(); area.repaint(); }
            });

            JScrollPane sp = new JScrollPane(area);
            sp.setOpaque(false);
            sp.getViewport().setOpaque(false);
            sp.setBorder(null);
            sp.getVerticalScrollBar().setUI(new ModernScrollBarUI());
            sp.getVerticalScrollBar().setPreferredSize(new Dimension(6, 0));
            add(sp, BorderLayout.CENTER);
        }

        public JTextArea getTextArea() { return area; }
        public String getText() { return area.getText(); }
        public void setText(String t) { area.setText(t); }
        public void setRows(int r) { area.setRows(r); }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(focused ? Color.WHITE : BG_INPUT);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
            g2.setColor(focused ? ACCENT : BORDER_SOFT);
            g2.setStroke(new BasicStroke(focused ? 1.8f : 1f));
            g2.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 14, 14);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class PillLabel extends JLabel {
        private final Color bg;
        public PillLabel(String text, Color bg, Color fg) {
            super(text);
            this.bg = bg;
            setForeground(fg);
            setFont(FONT_BADGE);
            setOpaque(false);
            setBorder(new EmptyBorder(4, 9, 4, 9));
        }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class AvatarCircle extends JComponent {
        private String initial;
        private final int size;
        private final Color c1, c2;

        public AvatarCircle(String name, int size, Color c1, Color c2) {
            this.size = size; this.c1 = c1; this.c2 = c2;
            setInitial(name);
            setPreferredSize(new Dimension(size, size));
            setMinimumSize(new Dimension(size, size));
            setMaximumSize(new Dimension(size, size));
        }

        public void setInitial(String name) {
            this.initial = (name == null || name.isBlank()) ? "U" : name.trim().substring(0, 1).toUpperCase();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setPaint(new GradientPaint(0, 0, c1, size, size, c2));
            g2.fillOval(0, 0, size, size);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Segoe UI", Font.BOLD, Math.max(12, size * 42 / 100)));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(initial, (size - fm.stringWidth(initial)) / 2, (size - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }

    private static class MiniProgressBar extends JComponent {
        private final double ratio;
        private final Color fg, bg;
        public MiniProgressBar(double ratio, Color fg, Color bg) {
            this.ratio = Math.max(0.0, Math.min(1.0, ratio));
            this.fg = fg; this.bg = bg;
            setPreferredSize(new Dimension(120, 7));
        }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, w, h, h, h);
            g2.setPaint(new GradientPaint(0, 0, fg, w, 0, ACCENT_LIGHT));
            g2.fillRoundRect(0, 0, Math.max(h, (int) (w * ratio)), h, h, h);
            g2.dispose();
        }
    }

    private static class BrandIcon extends JComponent {
        private final int size;
        public BrandIcon(int size) {
            this.size = size;
            setPreferredSize(new Dimension(size, size));
        }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setPaint(new GradientPaint(0, 0, new Color(167, 139, 250), size, size, ACCENT));
            g2.fillRoundRect(0, 0, size, size, size / 3, size / 3);
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(Math.max(1.6f, size / 18f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int pad = size / 4;
            g2.drawRoundRect(pad, pad + size / 14, size - pad * 2, size - pad * 2 - size / 10, 4, 4);
            g2.drawLine(pad, pad + size / 10, size / 2, size / 2 + size / 20);
            g2.drawLine(size - pad, pad + size / 10, size / 2, size / 2 + size / 20);
            g2.dispose();
        }
    }

    private enum IconType {
        HOME, SEND, OUTBOX, INBOX, CONTACTS, STAR, STAR_FILLED,
        UNDO, LOGOUT, SAVE, SEARCH, TRASH, CHECK_CIRCLE, INFO_CIRCLE
    }

    private static class VectorIcon extends JComponent implements Icon {
        private final IconType type;
        private final int size;
        private final Color color;
        public VectorIcon(IconType type, int size, Color color) {
            this.type = type; this.size = size; this.color = color;
            setPreferredSize(new Dimension(size, size));
            setMinimumSize(new Dimension(size, size));
            setMaximumSize(new Dimension(size, size));
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            drawVectorIcon(g2, type, 0, 0, size, color);
            g2.dispose();
        }
        @Override public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            drawVectorIcon(g2, type, x, y, size, color);
            g2.dispose();
        }
        @Override public int getIconWidth() { return size; }
        @Override public int getIconHeight() { return size; }
    }

    private static void drawVectorIcon(Graphics2D g2, IconType type, int x, int y, int s, Color color) {
        g2.setColor(color);
        g2.setStroke(new BasicStroke(Math.max(1.5f, s / 10f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int p = Math.max(2, s / 8);
        switch (type) {
            case HOME: {
                int[] hx = {x + p, x + s / 2, x + s - p};
                int[] hy = {y + s / 2, y + p, y + s / 2};
                g2.drawPolyline(hx, hy, 3);
                g2.drawRect(x + p + 2, y + s / 2, s - (p + 2) * 2, s / 2 - p);
                break;
            }
            case SEND: {
                int[] sx = {x + p, x + s - p, x + s / 2 - 1, x + p};
                int[] sy = {y + s / 2 - 2, y + p, y + s - p, y + s / 2 - 2};
                g2.drawPolygon(sx, sy, 4);
                break;
            }
            case OUTBOX: {
                g2.drawRoundRect(x + p, y + p + 2, s - p * 2, s - p * 2 - 2, 4, 4);
                g2.drawLine(x + s / 2, y + p, x + s / 2, y + s / 2 + 2);
                g2.drawLine(x + s / 2 - 3, y + p + 3, x + s / 2, y + p);
                g2.drawLine(x + s / 2 + 3, y + p + 3, x + s / 2, y + p);
                break;
            }
            case INBOX: {
                g2.drawRoundRect(x + p, y + p + 2, s - p * 2, s - p * 2 - 2, 4, 4);
                g2.drawLine(x + p, y + s / 2 + 1, x + s / 2 - 2, y + s / 2 + 1);
                g2.drawLine(x + s / 2 + 2, y + s / 2 + 1, x + s - p, y + s / 2 + 1);
                g2.drawLine(x + s / 2, y + p + 1, x + s / 2, y + s / 2 + 3);
                break;
            }
            case CONTACTS: {
                g2.drawOval(x + s / 3, y + p, s / 3, s / 3);
                g2.drawArc(x + p, y + s / 2 + 1, s - p * 2, s / 2, 0, 180);
                break;
            }
            case STAR:
            case STAR_FILLED: {
                Path2D star = new Path2D.Double();
                double cx = x + s / 2.0, cy = y + s / 2.0;
                double outer = s * 0.44, inner = s * 0.19;
                for (int i = 0; i < 10; i++) {
                    double ang = Math.toRadians(-90 + i * 36);
                    double rad = (i % 2 == 0) ? outer : inner;
                    double px = cx + Math.cos(ang) * rad;
                    double py = cy + Math.sin(ang) * rad;
                    if (i == 0) star.moveTo(px, py); else star.lineTo(px, py);
                }
                star.closePath();
                if (type == IconType.STAR_FILLED) g2.fill(star); else g2.draw(star);
                break;
            }
            case UNDO: {
                g2.drawArc(x + p, y + p + 2, s - p * 2, s - p * 2, -90, 210);
                g2.drawLine(x + p + 1, y + p + 1, x + p + 1, y + p + 6);
                g2.drawLine(x + p + 1, y + p + 6, x + p + 6, y + p + 6);
                break;
            }
            case LOGOUT: {
                g2.drawLine(x + p, y + p, x + p, y + s - p);
                g2.drawLine(x + p, y + p, x + s / 2, y + p);
                g2.drawLine(x + p, y + s - p, x + s / 2, y + s - p);
                g2.drawLine(x + s / 2 - 2, y + s / 2, x + s - p, y + s / 2);
                g2.drawLine(x + s - p - 3, y + s / 2 - 3, x + s - p, y + s / 2);
                g2.drawLine(x + s - p - 3, y + s / 2 + 3, x + s - p, y + s / 2);
                break;
            }
            case SAVE: {
                g2.drawRoundRect(x + p, y + p, s - p * 2, s - p * 2, 3, 3);
                g2.drawRect(x + p + 3, y + p, s - (p + 3) * 2, s / 3);
                g2.drawRect(x + p + 3, y + s / 2 + 1, s - (p + 3) * 2, s / 3 - 1);
                break;
            }
            case SEARCH: {
                int d = (int) (s * 0.56);
                g2.drawOval(x + p, y + p, d, d);
                g2.drawLine(x + p + d - 1, y + p + d - 1, x + s - p, y + s - p);
                break;
            }
            case TRASH: {
                g2.drawLine(x + p, y + p + 2, x + s - p, y + p + 2);
                g2.drawRoundRect(x + p + 2, y + p + 2, s - (p + 2) * 2, s - p * 2 - 2, 3, 3);
                g2.drawLine(x + s / 2 - 2, y + p, x + s / 2 + 2, y + p);
                break;
            }
            case CHECK_CIRCLE: {
                g2.drawOval(x + 1, y + 1, s - 2, s - 2);
                g2.drawLine(x + s / 4 + 1, y + s / 2, x + s / 2 - 1, y + s * 3 / 4 - 1);
                g2.drawLine(x + s / 2 - 1, y + s * 3 / 4 - 1, x + s * 3 / 4, y + s / 3);
                break;
            }
            case INFO_CIRCLE: {
                g2.drawOval(x + 1, y + 1, s - 2, s - 2);
                g2.drawLine(x + s / 2, y + s / 2 - 1, x + s / 2, y + s * 3 / 4);
                g2.fillOval(x + s / 2 - 1, y + s / 4, 2, 2);
                break;
            }
        }
    }

    private static class ModernScrollBarUI extends BasicScrollBarUI {
        @Override protected void configureScrollBarColors() {
            thumbColor = new Color(196, 181, 253);
            trackColor = new Color(0, 0, 0, 0);
        }
        @Override protected JButton createDecreaseButton(int o) { return zeroBtn(); }
        @Override protected JButton createIncreaseButton(int o) { return zeroBtn(); }
        private JButton zeroBtn() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            return b;
        }
        @Override protected void paintTrack(Graphics g, JComponent c, Rectangle r) { }
        @Override protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            if (r.isEmpty() || !scrollbar.isEnabled()) return;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isDragging ? ACCENT : thumbColor);
            g2.fillRoundRect(r.x + 1, r.y + 2, r.width - 2, Math.max(20, r.height - 4), 8, 8);
            g2.dispose();
        }
    }

    private static class VerticalPanel extends JPanel implements Scrollable {
        public VerticalPanel() {
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setOpaque(false);
        }
        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        @Override public int getScrollableUnitIncrement(Rectangle vr, int o, int d) { return 18; }
        @Override public int getScrollableBlockIncrement(Rectangle vr, int o, int d) { return 64; }
        @Override public boolean getScrollableTracksViewportWidth() { return true; }
        @Override public boolean getScrollableTracksViewportHeight() { return false; }
    }

    private static class WrapPanel extends JPanel {
        public WrapPanel(int hgap, int vgap) {
            super(new WrapLayout(FlowLayout.LEFT, hgap, vgap));
        }
    }

    private static class WrapLayout extends FlowLayout {
        public WrapLayout(int align, int hgap, int vgap) {
            super(align, hgap, vgap);
        }
        @Override public Dimension preferredLayoutSize(Container target) { return layoutSize(target, true); }
        @Override public Dimension minimumLayoutSize(Container target) {
            Dimension d = layoutSize(target, false);
            d.width -= (getHgap() + 1);
            return d;
        }
        private Dimension layoutSize(Container target, boolean preferred) {
            synchronized (target.getTreeLock()) {
                int targetWidth = target.getWidth();
                Container container = target;
                while (container.getSize().width == 0 && container.getParent() != null) {
                    container = container.getParent();
                }
                if (targetWidth == 0) targetWidth = container.getWidth();
                if (targetWidth == 0) targetWidth = Integer.MAX_VALUE;

                int hgap = getHgap(), vgap = getVgap();
                Insets insets = target.getInsets();
                int maxWidth = targetWidth - (insets.left + insets.right + hgap * 2);
                Dimension dim = new Dimension(0, 0);
                int rowWidth = 0, rowHeight = 0;

                for (int i = 0; i < target.getComponentCount(); i++) {
                    Component m = target.getComponent(i);
                    if (!m.isVisible()) continue;
                    Dimension d = preferred ? m.getPreferredSize() : m.getMinimumSize();
                    if (rowWidth + d.width > maxWidth && rowWidth > 0) {
                        dim.width = Math.max(dim.width, rowWidth);
                        dim.height += rowHeight + vgap;
                        rowWidth = 0;
                        rowHeight = 0;
                    }
                    if (rowWidth != 0) rowWidth += hgap;
                    rowWidth += d.width;
                    rowHeight = Math.max(rowHeight, d.height);
                }
                dim.width = Math.max(dim.width, rowWidth) + insets.left + insets.right + hgap * 2;
                dim.height += rowHeight + insets.top + insets.bottom + vgap * 2;
                return dim;
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GUI().setVisible(true));
    }
}