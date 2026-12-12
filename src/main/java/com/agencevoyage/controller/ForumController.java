package com.agencevoyage.controller;
import com.agencevoyage.dao.PostDAO;
import com.agencevoyage.model.Post;
import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import javafx.geometry.Pos;
import javafx.util.Duration;
import java.io.File;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;

public class ForumController implements Initializable {
    @FXML private ImageView profileImageView;
    @FXML private Circle profileCircle;
    @FXML private Label nameLabel;
    @FXML private Label postsCountLabel;
    @FXML private Button addNewPostBtn;
    @FXML private Button addProfileBtn;
    @FXML private VBox feedContainer;
    @FXML private TilePane myPhotoGrid;
    @FXML private TabPane mainTabPane;

    private PostDAO postDAO = new PostDAO();
    private String currentUser;
    private String profilePicPath = "";
    private boolean isDarkMode = false;
    private Button darkModeBtn;

    private static final String[] REACTION_TYPES = {"\u2764\uFE0F", "\uD83D\uDE02", "\uD83D\uDE2E", "\uD83D\uDE22", "\u2708\uFE0F"};
    private static final String[] REACTION_LABELS = {"J'adore", "Haha", "Wow", "Triste", "Voyage"};

    // Dark mode color helpers
    private String bgColor() { return isDarkMode ? "#1a1a2e" : "#f0f2f5"; }
    private String cardColor() { return isDarkMode ? "#16213e" : "white"; }
    private String textColor() { return isDarkMode ? "#e0e0e0" : "#1a1a2e"; }
    private String subtextColor() { return isDarkMode ? "#8899aa" : "#65676b"; }
    private String inputBg() { return isDarkMode ? "#0f3460" : "#f0f2f5"; }
    private String borderColor() { return isDarkMode ? "#0f3460" : "#e4e6eb"; }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        currentUser = postDAO.getCurrentUsername();
        String savedPhoto = postDAO.getProfilePhotoPath(currentUser);
        if (savedPhoto != null && !savedPhoto.isEmpty()) {
            profilePicPath = savedPhoto;
            applyProfileImage(profilePicPath);
        } else { loadDefaultAvatar(); }
        nameLabel.setText(currentUser);

        Button editNameBtn = new Button("\u270F");
        editNameBtn.setStyle("-fx-background-color: #f0f2f5; -fx-text-fill: #1565c0; -fx-font-size: 14; -fx-cursor: hand; -fx-padding: 4 10; -fx-background-radius: 50; -fx-min-width: 32; -fx-min-height: 32; -fx-max-width: 32; -fx-max-height: 32; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 4, 0, 0, 1);");
        editNameBtn.setTooltip(new Tooltip("Modifier le nom"));
        editNameBtn.setOnAction(e -> changeUserName());

        darkModeBtn = new Button("\uD83C\uDF19");
        darkModeBtn.setStyle("-fx-background-color: #f0f2f5; -fx-text-fill: #1565c0; -fx-font-size: 14; -fx-cursor: hand; -fx-padding: 4 10; -fx-background-radius: 50; -fx-min-width: 32; -fx-min-height: 32; -fx-max-width: 32; -fx-max-height: 32; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 4, 0, 0, 1);");
        darkModeBtn.setTooltip(new Tooltip("Mode Sombre / Clair"));
        darkModeBtn.setOnAction(e -> toggleDarkMode());

        if (nameLabel.getParent() instanceof Pane parent) {
            int index = parent.getChildren().indexOf(nameLabel);
            if (index != -1) {
                parent.getChildren().remove(index);
                HBox nameBox = new HBox(8, nameLabel, editNameBtn, darkModeBtn);
                nameBox.setAlignment(Pos.CENTER);
                parent.getChildren().add(index, nameBox);
            }
        }
        postsCountLabel.setStyle("-fx-text-fill: #65676b; -fx-font-size: 13;");
        addProfileBtn.setOnAction(e -> showProfileOptions());
        addNewPostBtn.setOnAction(e -> addNewPost());
        refreshAll();
    }

    // ==================== DARK MODE ====================
    private void toggleDarkMode() {
        isDarkMode = !isDarkMode;
        darkModeBtn.setText(isDarkMode ? "\u2600\uFE0F" : "\uD83C\uDF19");
        darkModeBtn.setStyle("-fx-background-color: " + (isDarkMode ? "#0f3460" : "#f0f2f5") + "; -fx-text-fill: " + (isDarkMode ? "#ffd700" : "#1565c0") + "; -fx-font-size: 14; -fx-cursor: hand; -fx-padding: 4 10; -fx-background-radius: 50; -fx-min-width: 32; -fx-min-height: 32; -fx-max-width: 32; -fx-max-height: 32;");
        applyDarkMode();
        refreshAll();
    }

    private void applyDarkMode() {
        Node root = feedContainer.getScene().getRoot();
        FadeTransition fade = new FadeTransition(Duration.millis(300), root);
        fade.setFromValue(0.85); fade.setToValue(1.0); fade.play();
        if (root instanceof Pane pane) pane.setStyle("-fx-background-color: " + bgColor() + ";");
        nameLabel.setStyle("-fx-font-size: 24; -fx-text-fill: " + textColor() + "; -fx-font-weight: bold;");
        postsCountLabel.setStyle("-fx-text-fill: " + subtextColor() + "; -fx-font-size: 13;");
    }

    // ==================== AVATAR HELPERS ====================
    private void applyProfileImage(String path) {
        try {
            Image img = new Image("file:" + path, 124, 124, false, true);
            profileImageView.setImage(img); profileImageView.setFitWidth(124); profileImageView.setFitHeight(124);
            profileImageView.setPreserveRatio(false); profileImageView.setSmooth(true);
            profileImageView.setClip(new Circle(62, 62, 62));
        } catch (Exception ignored) {}
    }
    private void loadDefaultAvatar() {
        try {
            Image defaultImg = new Image(getClass().getResourceAsStream("/default_avatar.png"));
            if (defaultImg != null) {
                profileImageView.setImage(defaultImg); profileImageView.setFitWidth(124); profileImageView.setFitHeight(124);
                profileImageView.setPreserveRatio(false); profileImageView.setSmooth(true);
                profileImageView.setClip(new Circle(62, 62, 62));
            }
        } catch (Exception e) {}
    }
    private Node createAvatarNode(String username, String photoPath, double size) {
        if (photoPath != null && !photoPath.isEmpty()) {
            try {
                ImageView av = new ImageView(new Image("file:" + photoPath, size, size, false, true));
                av.setFitWidth(size); av.setFitHeight(size); av.setPreserveRatio(false); av.setSmooth(true);
                av.setClip(new Circle(size/2, size/2, size/2));
                return av;
            } catch (Exception ex) {}
        }
        Label avatar = new Label(username.substring(0, 1).toUpperCase());
        avatar.setStyle("-fx-background-color: linear-gradient(to bottom right, #1565c0, #42a5f5); -fx-background-radius: 50; -fx-min-width: " + size + "; -fx-min-height: " + size + "; -fx-max-width: " + size + "; -fx-max-height: " + size + "; -fx-text-fill: white; -fx-font-size: " + (size*0.4) + "; -fx-font-weight: bold; -fx-alignment: center;");
        return avatar;
    }

    // ==================== PROFILE OPTIONS ====================
    private void showProfileOptions() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Photo de profil"); alert.setHeaderText("Que veux-tu faire ?");
        if (profilePicPath.isEmpty()) {
            alert.setContentText("Aucune photo de profil pour l'instant.");
            alert.getButtonTypes().setAll(new ButtonType("Ajouter une photo"), new ButtonType("Annuler"));
        } else {
            alert.setContentText("Photo actuelle");
            alert.getButtonTypes().setAll(new ButtonType("Changer la photo"), new ButtonType("Supprimer la photo"), new ButtonType("Annuler"));
        }
        alert.showAndWait().ifPresent(response -> {
            if (response.getText().contains("Ajouter") || response.getText().contains("Changer")) { chooseNewProfilePicture(); }
            else if (response.getText().contains("Supprimer")) {
                profilePicPath = ""; postDAO.updateProfilePhoto(currentUser, null); loadDefaultAvatar();
                showSuccessDialog("Photo de profil supprimee !");
            }
        });
    }
    private void chooseNewProfilePicture() {
        FileChooser fc = new FileChooser();
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Images", "*.jpg", "*.png", "*.jpeg"));
        File file = fc.showOpenDialog(null);
        if (file != null) {
            profilePicPath = file.getAbsolutePath(); applyProfileImage(profilePicPath);
            postDAO.updateProfilePhoto(currentUser, profilePicPath);
            showSuccessDialog("Photo de profil mise a jour !");
        }
    }

    // ==================== ADD NEW POST ====================
    private void addNewPost() {
        Dialog<String> dialog = new Dialog<>(); dialog.setTitle("Nouveau Post");
        VBox mc = new VBox(0); mc.setStyle("-fx-background-color: linear-gradient(to bottom right, #1e88e5, #1565c0); -fx-background-radius: 20; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 25, 0, 0, 8);"); mc.setPrefWidth(480);
        HBox hb = new HBox(); hb.setAlignment(Pos.CENTER_RIGHT); hb.setStyle("-fx-padding: 12 16 0 16;");
        Button closebtn = new Button("\u2715"); closebtn.setStyle("-fx-background-color: rgba(255,255,255,0.2); -fx-text-fill: white; -fx-font-size: 14; -fx-font-weight: bold; -fx-background-radius: 50; -fx-min-width: 32; -fx-min-height: 32; -fx-cursor: hand;");
        closebtn.setOnAction(e -> dialog.close()); hb.getChildren().add(closebtn);
        Label ic = new Label("\uD83D\uDCDD"); ic.setStyle("-fx-font-size: 40; -fx-padding: 0 0 5 0;"); ic.setAlignment(Pos.CENTER);
        Label tl = new Label("Creer une publication"); tl.setStyle("-fx-text-fill: white; -fx-font-size: 22; -fx-font-weight: bold;");
        Label sl = new Label("Partagez un moment de votre voyage"); sl.setStyle("-fx-text-fill: rgba(255,255,255,0.8); -fx-font-size: 13;");
        VBox fc2 = new VBox(16); fc2.setStyle("-fx-background-color: white; -fx-background-radius: 16; -fx-padding: 24;");
        HBox ur = new HBox(10); ur.setAlignment(Pos.CENTER_LEFT);
        Node postAvatar = createAvatarNode(currentUser, profilePicPath, 42);
        VBox ui = new VBox(1); Label un = new Label(currentUser); un.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-text-fill: #1a1a2e;");
        Label pl = new Label("\uD83C\uDF0D Publication publique"); pl.setStyle("-fx-font-size: 11; -fx-text-fill: #65676b;");
        ui.getChildren().addAll(un, pl); ur.getChildren().addAll(postAvatar, ui);
        Label dt = new Label("Quoi de neuf ?"); dt.setStyle("-fx-text-fill: #444; -fx-font-size: 12; -fx-font-weight: bold;");
        TextArea da = new TextArea(); da.setPromptText("Decrivez votre photo..."); da.setPrefRowCount(4); da.setWrapText(true);
        da.setStyle("-fx-background-color: #f0f2f5; -fx-background-radius: 12; -fx-border-color: #e4e6eb; -fx-border-radius: 12; -fx-padding: 12; -fx-font-size: 14;");
        Label pt = new Label("\uD83D\uDCF7 Ajouter une photo"); pt.setStyle("-fx-text-fill: #444; -fx-font-size: 12; -fx-font-weight: bold;");
        HBox pb = new HBox(12); pb.setAlignment(Pos.CENTER_LEFT); pb.setStyle("-fx-background-color: #f0f2f5; -fx-background-radius: 12; -fx-border-color: #e4e6eb; -fx-border-radius: 12; -fx-border-style: dashed; -fx-padding: 16; -fx-cursor: hand;");
        Label pi = new Label("\uD83D\uDDBC"); pi.setStyle("-fx-font-size: 28;");
        Label pla = new Label("Cliquez pour choisir une image..."); pla.setStyle("-fx-text-fill: #65676b; -fx-font-size: 13;");
        ImageView pv = new ImageView(); pv.setFitWidth(60); pv.setFitHeight(60); pv.setPreserveRatio(true); pv.setVisible(false); pv.setManaged(false);
        pb.getChildren().addAll(pi, pla, pv);
        final File[] sf = {null};
        Button cpb = new Button("\uD83D\uDCC1  Parcourir"); cpb.setStyle("-fx-background-color: #e7f3ff; -fx-text-fill: #1565c0; -fx-font-size: 13; -fx-font-weight: bold; -fx-background-radius: 10; -fx-padding: 8 20; -fx-cursor: hand;");
        cpb.setOnAction(e -> {
            FileChooser fch = new FileChooser(); fch.getExtensionFilters().add(new FileChooser.ExtensionFilter("Images", "*.jpg", "*.png", "*.jpeg"));
            File f = fch.showOpenDialog(null);
            if (f != null) { sf[0] = f; pla.setText(f.getName()); pi.setText("\u2705");
                try { pv.setImage(new Image("file:" + f.getAbsolutePath(), 60, 60, true, true)); pv.setVisible(true); pv.setManaged(true); } catch (Exception x) {}
                pb.setStyle("-fx-background-color: #f0f2f5; -fx-background-radius: 12; -fx-border-color: #1565c0; -fx-border-radius: 12; -fx-border-style: dashed; -fx-padding: 16;"); }
        });
        pb.setOnMouseClicked(e -> cpb.fire());
        Button pub = new Button("\uD83D\uDCE4  Publier"); pub.setStyle("-fx-background-color: linear-gradient(to right, #1e88e5, #1565c0); -fx-text-fill: white; -fx-font-size: 15; -fx-font-weight: bold; -fx-background-radius: 12; -fx-padding: 12 24; -fx-cursor: hand;"); pub.setMaxWidth(Double.MAX_VALUE);
        pub.setOnAction(e -> {
            String txt = da.getText().trim();
            if (txt.isEmpty() || sf[0] == null) { return; }
            postDAO.ajouterPost(new Post(0, currentUser, txt, sf[0].getAbsolutePath(), 0, new java.util.Date()));
            refreshAll(); dialog.close(); showSuccessDialog("Publication ajoutee avec succes !");
        });
        Button can = new Button("Annuler"); can.setStyle("-fx-background-color: transparent; -fx-text-fill: #65676b; -fx-font-size: 13; -fx-cursor: hand;"); can.setMaxWidth(Double.MAX_VALUE); can.setAlignment(Pos.CENTER); can.setOnAction(e -> dialog.close());
        fc2.getChildren().addAll(ur, new Separator(), dt, da, pt, pb, cpb, pub, can);
        VBox hc = new VBox(4, ic, tl, sl); hc.setAlignment(Pos.CENTER); hc.setStyle("-fx-padding: 0 24 20 24;");
        VBox fw = new VBox(fc2); fw.setStyle("-fx-padding: 0 16 20 16;");
        mc.getChildren().addAll(hb, hc, fw);
        DialogPane dp = dialog.getDialogPane(); dp.setContent(mc); dp.setStyle("-fx-background-color: transparent; -fx-padding: 0;");
        dp.getButtonTypes().add(ButtonType.CLOSE); Node cn = dp.lookupButton(ButtonType.CLOSE); if (cn != null) { cn.setManaged(false); cn.setVisible(false); }
        dialog.setOnShown(e -> { if (dp.getScene() != null) dp.getScene().setFill(Color.TRANSPARENT); da.requestFocus(); });
        dialog.showAndWait();
    }

    // ==================== REFRESH ====================
    private void refreshAll() { refreshFeed(); refreshMyGrid(); updatePostsCount(); }
    private void updatePostsCount() { postsCountLabel.setText(postDAO.getAllPosts().size() + " publications"); }

    private void refreshFeed() {
        feedContainer.getChildren().clear();
        feedContainer.getChildren().add(createSearchBar());
        for (Post p : postDAO.getAllPosts()) feedContainer.getChildren().add(createPostCard(p));
    }

    // ==================== SEARCH BAR ====================
    private VBox createSearchBar() {
        VBox sc = new VBox(10);
        sc.setStyle("-fx-background-color: " + cardColor() + "; -fx-background-radius: 14; -fx-padding: 16 20; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.06), 12, 0, 0, 2);");
        sc.setMaxWidth(550);

        HBox titleRow = new HBox(8); titleRow.setAlignment(Pos.CENTER_LEFT);
        Label si = new Label("\uD83D\uDD0D"); si.setStyle("-fx-font-size: 18;");
        Label st = new Label("Recherche & Filtres"); st.setStyle("-fx-font-size: 15; -fx-font-weight: bold; -fx-text-fill: " + textColor() + ";");
        titleRow.getChildren().addAll(si, st);

        TextField keywordField = new TextField();
        keywordField.setPromptText("\uD83D\uDD0E Rechercher par mot-cle, auteur...");
        keywordField.setStyle("-fx-background-color: " + inputBg() + "; -fx-background-radius: 20; -fx-padding: 10 18; -fx-font-size: 13; -fx-border-color: " + borderColor() + "; -fx-border-radius: 20; -fx-text-fill: " + textColor() + ";");

        HBox filtersRow = new HBox(8); filtersRow.setAlignment(Pos.CENTER_LEFT);
        TextField dateFrom = new TextField(); dateFrom.setPromptText("Du (YYYY-MM-DD)"); dateFrom.setPrefWidth(130);
        dateFrom.setStyle("-fx-background-color: " + inputBg() + "; -fx-background-radius: 10; -fx-padding: 6 10; -fx-font-size: 11; -fx-border-color: " + borderColor() + "; -fx-border-radius: 10; -fx-text-fill: " + textColor() + ";");
        TextField dateTo = new TextField(); dateTo.setPromptText("Au (YYYY-MM-DD)"); dateTo.setPrefWidth(130);
        dateTo.setStyle("-fx-background-color: " + inputBg() + "; -fx-background-radius: 10; -fx-padding: 6 10; -fx-font-size: 11; -fx-border-color: " + borderColor() + "; -fx-border-radius: 10; -fx-text-fill: " + textColor() + ";");
        Spinner<Integer> likesSpinner = new Spinner<>(0, 9999, 0); likesSpinner.setPrefWidth(90); likesSpinner.setEditable(true);
        Label likesLabel = new Label("\u2764 Min:"); likesLabel.setStyle("-fx-text-fill: " + subtextColor() + "; -fx-font-size: 11;");
        filtersRow.getChildren().addAll(dateFrom, dateTo, likesLabel, likesSpinner);

        HBox actionRow = new HBox(8); actionRow.setAlignment(Pos.CENTER_LEFT);
        ComboBox<String> sortBox = new ComboBox<>();
        sortBox.getItems().addAll("Plus recent", "Plus ancien", "Plus de likes", "Moins de likes");
        sortBox.setValue("Plus recent"); sortBox.setPrefWidth(130);

        Label resultsLabel = new Label(""); resultsLabel.setStyle("-fx-text-fill: " + subtextColor() + "; -fx-font-size: 12; -fx-font-style: italic;");
        resultsLabel.setVisible(false); resultsLabel.setManaged(false);

        Button searchButton = new Button("\uD83D\uDD0D Rechercher");
        searchButton.setStyle("-fx-background-color: linear-gradient(to right, #1565c0, #1e88e5); -fx-text-fill: white; -fx-font-size: 12; -fx-font-weight: bold; -fx-background-radius: 20; -fx-padding: 8 18; -fx-cursor: hand;");
        searchButton.setOnAction(e -> {
            String sortStr = sortBox.getValue(); String sortBy = "date_desc";
            if ("Plus ancien".equals(sortStr)) sortBy = "date_asc";
            else if ("Plus de likes".equals(sortStr)) sortBy = "likes_desc";
            else if ("Moins de likes".equals(sortStr)) sortBy = "likes_asc";
            String from = dateFrom.getText().trim(); String to = dateTo.getText().trim();
            List<Post> results = postDAO.searchPosts(keywordField.getText().trim(), from.isEmpty() ? null : from, to.isEmpty() ? null : to, likesSpinner.getValue(), sortBy);
            feedContainer.getChildren().clear();
            feedContainer.getChildren().add(sc);
            resultsLabel.setText("\uD83D\uDCCB " + results.size() + " resultat(s) trouve(s)");
            resultsLabel.setVisible(true); resultsLabel.setManaged(true);
            for (Post p : results) feedContainer.getChildren().add(createPostCard(p));
        });

        Button clearButton = new Button("\u2715 Effacer");
        clearButton.setStyle("-fx-background-color: " + inputBg() + "; -fx-text-fill: " + subtextColor() + "; -fx-font-size: 12; -fx-font-weight: bold; -fx-background-radius: 20; -fx-padding: 8 14; -fx-cursor: hand;");
        clearButton.setOnAction(e -> { keywordField.clear(); dateFrom.clear(); dateTo.clear(); likesSpinner.getValueFactory().setValue(0); sortBox.setValue("Plus recent"); resultsLabel.setVisible(false); resultsLabel.setManaged(false); refreshFeed(); });

        actionRow.getChildren().addAll(sortBox, searchButton, clearButton);
        sc.getChildren().addAll(titleRow, keywordField, filtersRow, actionRow, resultsLabel);
        return sc;
    }

    // ==================== POST CARD WITH EMOJI REACTIONS ====================
    private VBox createPostCard(Post p) {
        VBox card = new VBox(0);
        card.setStyle("-fx-background-color: " + cardColor() + "; -fx-background-radius: 12; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.06), 12, 0, 0, 2);");
        card.setMaxWidth(550);

        // Header
        HBox header = new HBox(10); header.setAlignment(Pos.CENTER_LEFT); header.setStyle("-fx-padding: 14 16 8 16;");
        Node avatarNode = createAvatarNode(p.getAuteur(), postDAO.getProfilePhotoPath(p.getAuteur()), 42);
        VBox nd = new VBox(1);
        Label an = new Label(p.getAuteur()); an.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-text-fill: " + textColor() + ";");
        Label dl = new Label(new SimpleDateFormat("dd MMM yyyy \u00b7 HH:mm").format(p.getDate())); dl.setStyle("-fx-font-size: 11; -fx-text-fill: " + subtextColor() + ";");
        nd.getChildren().addAll(an, dl); header.getChildren().addAll(avatarNode, nd);

        // Description
        Label desc = new Label(p.getDescription()); desc.setWrapText(true); desc.setStyle("-fx-font-size: 14; -fx-text-fill: " + textColor() + "; -fx-padding: 0 16 10 16;");

        // Image
        VBox imgC = new VBox();
        if (!p.getCheminPhoto().isEmpty()) { try { ImageView img = new ImageView(new Image("file:" + p.getCheminPhoto(), 550, 0, true, true)); img.setFitWidth(550); img.setPreserveRatio(true); img.setSmooth(true); imgC.getChildren().add(img); imgC.setAlignment(Pos.CENTER); } catch (Exception x) {} }

        // Reaction counts
        HBox reactionCountsRow = new HBox(6); reactionCountsRow.setAlignment(Pos.CENTER_LEFT); reactionCountsRow.setStyle("-fx-padding: 8 16 4 16;");
        Map<String, Integer> reactionCounts = postDAO.getReactionCounts(p.getId());
        int totalReactions = postDAO.getTotalReactions(p.getId());
        if (totalReactions > 0) {
            StringBuilder emojis = new StringBuilder();
            for (String key : reactionCounts.keySet()) emojis.append(key);
            Label re = new Label(emojis.toString()); re.setStyle("-fx-font-size: 14;");
            Label rc = new Label(String.valueOf(totalReactions)); rc.setStyle("-fx-font-size: 13; -fx-text-fill: " + subtextColor() + ";");
            reactionCountsRow.getChildren().addAll(re, rc);
        } else {
            Label nr = new Label("Soyez le premier a reagir !"); nr.setStyle("-fx-font-size: 12; -fx-text-fill: " + subtextColor() + "; -fx-font-style: italic;");
            reactionCountsRow.getChildren().add(nr);
        }

        Separator s1 = new Separator();

        // Emoji reaction buttons
        HBox emojiRow = new HBox(4); emojiRow.setAlignment(Pos.CENTER); emojiRow.setStyle("-fx-padding: 6 12;");
        String userReaction = postDAO.getUserReaction(p.getId(), currentUser);

        for (int i = 0; i < REACTION_TYPES.length; i++) {
            final String rt = REACTION_TYPES[i];
            Button eb = new Button(rt);
            boolean selected = rt.equals(userReaction);
            String normalStyle = "-fx-background-color: " + (isDarkMode ? "#0f3460" : "#f8f9fa") + "; -fx-font-size: 18; -fx-background-radius: 12; -fx-padding: 6 10; -fx-cursor: hand; -fx-border-color: transparent; -fx-border-radius: 12; -fx-border-width: 2;";
            String selectedStyle = "-fx-background-color: #e7f3ff; -fx-font-size: 18; -fx-background-radius: 12; -fx-padding: 6 10; -fx-cursor: hand; -fx-border-color: #1565c0; -fx-border-radius: 12; -fx-border-width: 2;";
            eb.setStyle(selected ? selectedStyle : normalStyle);
            eb.setTooltip(new Tooltip(REACTION_LABELS[i]));

            eb.setOnMouseEntered(ev -> { ScaleTransition st2 = new ScaleTransition(Duration.millis(150), eb); st2.setToX(1.25); st2.setToY(1.25); st2.play(); });
            eb.setOnMouseExited(ev -> { ScaleTransition st2 = new ScaleTransition(Duration.millis(150), eb); st2.setToX(1.0); st2.setToY(1.0); st2.play(); });

            eb.setOnAction(ev -> {
                String cur = postDAO.getUserReaction(p.getId(), currentUser);
                if (rt.equals(cur)) postDAO.removeReaction(p.getId(), currentUser);
                else postDAO.addOrUpdateReaction(p.getId(), currentUser, rt);
                refreshAll();
            });
            HBox.setHgrow(eb, Priority.ALWAYS); eb.setMaxWidth(Double.MAX_VALUE);
            emojiRow.getChildren().add(eb);
        }

        // Comment button
        Button commentBtn = new Button("\uD83D\uDCAC");
        commentBtn.setStyle("-fx-background-color: " + (isDarkMode ? "#0f3460" : "#f8f9fa") + "; -fx-font-size: 18; -fx-background-radius: 12; -fx-padding: 6 10; -fx-cursor: hand;");
        commentBtn.setTooltip(new Tooltip("Commenter"));
        HBox.setHgrow(commentBtn, Priority.ALWAYS); commentBtn.setMaxWidth(Double.MAX_VALUE);
        emojiRow.getChildren().add(commentBtn);

        Separator s2 = new Separator();

        // Comments section (hidden by default)
        VBox commentsSection = new VBox(8); commentsSection.setStyle("-fx-padding: 8 16 4 16;");
        commentsSection.setVisible(false); commentsSection.setManaged(false);
        for (String[] c : postDAO.getCommentsForPost(p.getId())) {
            HBox cr = new HBox(8); cr.setAlignment(Pos.TOP_LEFT);
            Node ca = createAvatarNode(c[0], postDAO.getProfilePhotoPath(c[0]), 32);
            VBox cb = new VBox(2); cb.setStyle("-fx-background-color: " + inputBg() + "; -fx-background-radius: 18; -fx-padding: 8 14;");
            Label cau = new Label(c[0]); cau.setStyle("-fx-font-size: 12; -fx-font-weight: bold; -fx-text-fill: " + textColor() + ";");
            Label ct = new Label(c[1]); ct.setStyle("-fx-font-size: 13; -fx-text-fill: " + textColor() + ";"); ct.setWrapText(true);
            cb.getChildren().addAll(cau, ct); cr.getChildren().addAll(ca, cb); commentsSection.getChildren().add(cr);
        }

        // Comment input
        HBox commentInput = new HBox(8); commentInput.setAlignment(Pos.CENTER_LEFT); commentInput.setStyle("-fx-padding: 6 16 14 16;");
        commentInput.setVisible(false); commentInput.setManaged(false);
        Node mca = createAvatarNode(currentUser, profilePicPath, 32);
        TextField cf = new TextField(); cf.setPromptText("Ecrire un commentaire..."); cf.setStyle("-fx-background-color: " + inputBg() + "; -fx-background-radius: 20; -fx-padding: 8 16; -fx-font-size: 13; -fx-border-color: transparent; -fx-text-fill: " + textColor() + ";");
        HBox.setHgrow(cf, Priority.ALWAYS);
        Button sb = new Button("\u27A4"); sb.setStyle("-fx-background-color: #1565c0; -fx-text-fill: white; -fx-font-size: 13; -fx-background-radius: 50; -fx-min-width: 34; -fx-min-height: 34; -fx-max-width: 34; -fx-max-height: 34; -fx-cursor: hand;");
        sb.setOnAction(e -> { String t = cf.getText().trim(); if (!t.isEmpty()) { postDAO.addComment(p.getId(), currentUser, t); cf.clear(); refreshAll(); } });
        cf.setOnAction(e -> sb.fire());
        commentInput.getChildren().addAll(mca, cf, sb);

        commentBtn.setOnAction(e -> {
            boolean show = !commentsSection.isVisible();
            commentsSection.setVisible(show); commentsSection.setManaged(show);
            commentInput.setVisible(show); commentInput.setManaged(show);
        });

        card.getChildren().addAll(header, desc, imgC, reactionCountsRow, s1, emojiRow, s2, commentsSection, commentInput);
        return card;
    }

    // ==================== MY GRID + STATS DASHBOARD ====================
    private void refreshMyGrid() {
        myPhotoGrid.getChildren().clear();
        myPhotoGrid.getChildren().add(createStatsDashboard());
        for (Post p : postDAO.getAllPosts()) {
            if (!p.getAuteur().equalsIgnoreCase(currentUser)) continue;
            VBox card = new VBox(0); card.setStyle("-fx-background-color: " + cardColor() + "; -fx-background-radius: 12; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.07), 10, 0, 0, 3);"); card.setPrefWidth(220);
            StackPane ip = new StackPane(); ImageView th = new ImageView();
            try { th.setImage(new Image("file:" + p.getCheminPhoto(), 220, 180, false, true)); th.setFitWidth(220); th.setFitHeight(170); th.setPreserveRatio(false); th.setSmooth(true); Rectangle cl = new Rectangle(220, 170); cl.setArcWidth(24); cl.setArcHeight(24); th.setClip(cl); } catch (Exception x) {}
            th.setOnMouseClicked(e -> showFullPost(p)); th.setStyle("-fx-cursor: hand;"); ip.getChildren().add(th);
            Label dl2 = new Label(p.getDescription()); dl2.setStyle("-fx-font-size: 12; -fx-text-fill: " + textColor() + "; -fx-padding: 8 12 4 12;"); dl2.setWrapText(true); dl2.setMaxWidth(200); dl2.setMaxHeight(36);
            Label dt2 = new Label(new SimpleDateFormat("dd MMM yyyy").format(p.getDate())); dt2.setStyle("-fx-font-size: 10; -fx-text-fill: " + subtextColor() + "; -fx-padding: 0 12 6 12;");
            HBox btns = new HBox(6); btns.setAlignment(Pos.CENTER); btns.setStyle("-fx-padding: 0 10 12 10;");
            Button cmb = new Button("\uD83D\uDCAC"); cmb.setStyle("-fx-background-color: #e7f3ff; -fx-text-fill: #1565c0; -fx-font-size: 13; -fx-background-radius: 8; -fx-padding: 6 16; -fx-cursor: hand;"); cmb.setOnAction(e -> showComments(p));
            Button deb = new Button("\uD83D\uDDD1"); deb.setStyle("-fx-background-color: #ffebee; -fx-text-fill: #c62828; -fx-font-size: 13; -fx-background-radius: 8; -fx-padding: 6 16; -fx-cursor: hand;");
            deb.setOnAction(e -> showDeleteConfirmation(p));
            Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS); btns.getChildren().addAll(cmb, sp, deb);
            card.getChildren().addAll(ip, dl2, dt2, btns); myPhotoGrid.getChildren().add(card);
        }
    }

    // ==================== STATS DASHBOARD ====================
    private VBox createStatsDashboard() {
        VBox statsCard = new VBox(12);
        statsCard.setStyle("-fx-background-color: " + cardColor() + "; -fx-background-radius: 16; -fx-padding: 20; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 14, 0, 0, 4);");
        statsCard.setPrefWidth(680); statsCard.setMinWidth(680);

        HBox titleRow = new HBox(10); titleRow.setAlignment(Pos.CENTER_LEFT);
        Label statsIcon = new Label("\uD83D\uDCCA"); statsIcon.setStyle("-fx-font-size: 22;");
        Label statsTitle = new Label("Statistiques du profil"); statsTitle.setStyle("-fx-font-size: 18; -fx-font-weight: bold; -fx-text-fill: " + textColor() + ";");
        titleRow.getChildren().addAll(statsIcon, statsTitle);

        // Mini stat cards
        int postCount = postDAO.getPostCount(currentUser);
        int totalLikes = postDAO.getTotalLikesReceived(currentUser);
        int totalReactions = postDAO.getTotalReactionsReceived(currentUser);
        int totalComments = postDAO.getTotalCommentsReceived(currentUser);

        HBox statsCards = new HBox(12); statsCards.setAlignment(Pos.CENTER);
        statsCards.getChildren().addAll(
            createStatMiniCard("\uD83D\uDCDD", "Publications", String.valueOf(postCount), "#1565c0"),
            createStatMiniCard("\u2764\uFE0F", "Likes recus", String.valueOf(totalLikes), "#e53935"),
            createStatMiniCard("\uD83D\uDE00", "Reactions", String.valueOf(totalReactions), "#ff9800"),
            createStatMiniCard("\uD83D\uDCAC", "Commentaires", String.valueOf(totalComments), "#4caf50")
        );

        // Bar chart
        VBox chartSection = new VBox(8);
        chartSection.setStyle("-fx-background-color: " + inputBg() + "; -fx-background-radius: 12; -fx-padding: 16;");
        Label chartTitle = new Label("\uD83D\uDCC8 Publications par mois");
        chartTitle.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-text-fill: " + textColor() + ";");

        Map<String, Integer> postsPerMonth = postDAO.getPostsPerMonth(currentUser);
        HBox barChart = new HBox(8); barChart.setAlignment(Pos.BOTTOM_CENTER); barChart.setPrefHeight(120);
        int maxVal = postsPerMonth.values().stream().mapToInt(v -> v).max().orElse(1);
        if (maxVal == 0) maxVal = 1;

        if (postsPerMonth.isEmpty()) {
            Label noData = new Label("Pas encore de donnees"); noData.setStyle("-fx-text-fill: " + subtextColor() + "; -fx-font-size: 13;");
            barChart.getChildren().add(noData);
        } else {
            for (Map.Entry<String, Integer> entry : postsPerMonth.entrySet()) {
                VBox barGroup = new VBox(4); barGroup.setAlignment(Pos.BOTTOM_CENTER);
                Label valLabel = new Label(String.valueOf(entry.getValue())); valLabel.setStyle("-fx-font-size: 10; -fx-font-weight: bold; -fx-text-fill: " + textColor() + ";");
                double barHeight = Math.max(10, (entry.getValue() * 100.0) / maxVal);
                Region bar = new Region(); bar.setPrefWidth(36); bar.setPrefHeight(barHeight);
                bar.setStyle("-fx-background-color: linear-gradient(to top, #1565c0, #42a5f5); -fx-background-radius: 6 6 0 0;");
                String monthLabel = entry.getKey().length() > 5 ? entry.getKey().substring(5) : entry.getKey();
                Label mLabel = new Label(monthLabel); mLabel.setStyle("-fx-font-size: 10; -fx-text-fill: " + subtextColor() + ";");
                barGroup.getChildren().addAll(valLabel, bar, mLabel);
                barChart.getChildren().add(barGroup);
            }
        }
        chartSection.getChildren().addAll(chartTitle, barChart);

        // Reaction breakdown
        VBox reactionSection = new VBox(8);
        reactionSection.setStyle("-fx-background-color: " + inputBg() + "; -fx-background-radius: 12; -fx-padding: 16;");
        Label reactTitle = new Label("\uD83D\uDE00 Repartition des reactions recues");
        reactTitle.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-text-fill: " + textColor() + ";");
        Map<String, Integer> reactionBreakdown = postDAO.getReactionBreakdownForUser(currentUser);
        HBox reactChart = new HBox(12); reactChart.setAlignment(Pos.CENTER_LEFT);
        if (reactionBreakdown.isEmpty()) {
            Label nr = new Label("Aucune reaction pour le moment"); nr.setStyle("-fx-text-fill: " + subtextColor() + "; -fx-font-size: 13;");
            reactChart.getChildren().add(nr);
        } else {
            int totalR = reactionBreakdown.values().stream().mapToInt(v -> v).sum();
            for (Map.Entry<String, Integer> entry : reactionBreakdown.entrySet()) {
                VBox ri = new VBox(2); ri.setAlignment(Pos.CENTER);
                Label emoji = new Label(entry.getKey()); emoji.setStyle("-fx-font-size: 24;");
                Label count = new Label(String.valueOf(entry.getValue())); count.setStyle("-fx-font-size: 13; -fx-font-weight: bold; -fx-text-fill: " + textColor() + ";");
                int pct = totalR > 0 ? (entry.getValue() * 100 / totalR) : 0;
                Label pctLabel = new Label(pct + "%"); pctLabel.setStyle("-fx-font-size: 10; -fx-text-fill: " + subtextColor() + ";");
                ri.getChildren().addAll(emoji, count, pctLabel);
                reactChart.getChildren().add(ri);
            }
        }
        reactionSection.getChildren().addAll(reactTitle, reactChart);

        statsCard.getChildren().addAll(titleRow, new Separator(), statsCards, chartSection, reactionSection);
        return statsCard;
    }

    private VBox createStatMiniCard(String icon, String label, String value, String color) {
        VBox mini = new VBox(4); mini.setAlignment(Pos.CENTER);
        mini.setStyle("-fx-background-color: " + inputBg() + "; -fx-background-radius: 14; -fx-padding: 14 20; -fx-min-width: 140;");
        HBox.setHgrow(mini, Priority.ALWAYS);
        Label iconLbl = new Label(icon); iconLbl.setStyle("-fx-font-size: 24;");
        Label valueLbl = new Label(value); valueLbl.setStyle("-fx-font-size: 22; -fx-font-weight: bold; -fx-text-fill: " + color + ";");
        Label nameLbl = new Label(label); nameLbl.setStyle("-fx-font-size: 11; -fx-text-fill: " + subtextColor() + ";");
        mini.getChildren().addAll(iconLbl, valueLbl, nameLbl);
        return mini;
    }

    // ==================== DELETE CONFIRMATION ====================
    private void showDeleteConfirmation(Post p) {
        Dialog<Boolean> dialog = new Dialog<>(); dialog.setTitle("Supprimer"); dialog.setHeaderText(null);
        VBox mainContainer = new VBox(0);
        mainContainer.setStyle("-fx-background-color: white; -fx-background-radius: 20; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.25), 30, 0, 0, 8);");
        mainContainer.setPrefWidth(400); mainContainer.setAlignment(Pos.CENTER);
        VBox topBanner = new VBox(8); topBanner.setAlignment(Pos.CENTER);
        topBanner.setStyle("-fx-background-color: linear-gradient(to bottom right, #e53935, #ef5350); -fx-background-radius: 20 20 0 0; -fx-padding: 28 24 22 24;");
        StackPane iconCircle = new StackPane();
        iconCircle.setStyle("-fx-background-color: rgba(255,255,255,0.2); -fx-background-radius: 50; -fx-min-width: 70; -fx-min-height: 70; -fx-max-width: 70; -fx-max-height: 70;");
        Label trashIcon = new Label("\uD83D\uDDD1"); trashIcon.setStyle("-fx-font-size: 32;"); iconCircle.getChildren().add(trashIcon);
        Label titleLabel = new Label("Supprimer cette publication ?"); titleLabel.setStyle("-fx-text-fill: white; -fx-font-size: 19; -fx-font-weight: bold;");
        topBanner.getChildren().addAll(iconCircle, titleLabel);
        VBox contentArea = new VBox(10); contentArea.setAlignment(Pos.CENTER); contentArea.setStyle("-fx-padding: 20 28 8 28;");
        Label messageLabel = new Label("Cette action est irreversible.\nLa publication sera definitivement supprimee.");
        messageLabel.setStyle("-fx-text-fill: #555; -fx-font-size: 13.5;"); messageLabel.setWrapText(true); messageLabel.setAlignment(Pos.CENTER);
        contentArea.getChildren().add(messageLabel);
        VBox buttonsArea = new VBox(10); buttonsArea.setAlignment(Pos.CENTER); buttonsArea.setStyle("-fx-padding: 14 28 24 28;");
        Button deleteBtn = new Button("\uD83D\uDDD1  Oui, supprimer");
        deleteBtn.setStyle("-fx-background-color: linear-gradient(to right, #e53935, #ef5350); -fx-text-fill: white; -fx-font-size: 14; -fx-font-weight: bold; -fx-background-radius: 12; -fx-padding: 12 24; -fx-cursor: hand;");
        deleteBtn.setMaxWidth(Double.MAX_VALUE);
        deleteBtn.setOnAction(e -> { postDAO.supprimerPost(p.getId()); refreshAll(); dialog.close(); showSuccessDialog("Publication supprimee avec succes !"); });
        Button cancelBtn = new Button("Annuler");
        cancelBtn.setStyle("-fx-background-color: #f0f2f5; -fx-text-fill: #65676b; -fx-font-size: 13; -fx-font-weight: bold; -fx-background-radius: 12; -fx-padding: 10 24; -fx-cursor: hand;");
        cancelBtn.setMaxWidth(Double.MAX_VALUE); cancelBtn.setOnAction(e -> dialog.close());
        buttonsArea.getChildren().addAll(deleteBtn, cancelBtn);
        mainContainer.getChildren().addAll(topBanner, contentArea, buttonsArea);
        DialogPane dp = dialog.getDialogPane(); dp.setContent(mainContainer); dp.setStyle("-fx-background-color: transparent; -fx-padding: 0;");
        dp.getButtonTypes().add(ButtonType.CLOSE); Node closeNode = dp.lookupButton(ButtonType.CLOSE); if (closeNode != null) { closeNode.setManaged(false); closeNode.setVisible(false); }
        dialog.setOnShown(e -> { if (dp.getScene() != null) dp.getScene().setFill(Color.TRANSPARENT); });
        dialog.showAndWait();
    }

    // ==================== FULL POST VIEW ====================
    private void showFullPost(Post p) {
        Dialog<Void> d = new Dialog<>(); d.setTitle("Publication"); d.setHeaderText(null);
        HBox mainLayout = new HBox(0);
        mainLayout.setStyle("-fx-background-color: " + cardColor() + "; -fx-background-radius: 16; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 30, 0, 0, 8);");
        mainLayout.setPrefWidth(750); mainLayout.setPrefHeight(520);
        StackPane imageArea = new StackPane();
        imageArea.setStyle("-fx-background-color: #1a1a2e; -fx-background-radius: 16 0 0 16;"); imageArea.setPrefWidth(380); imageArea.setMinWidth(380);
        try { ImageView postImg = new ImageView(new Image("file:" + p.getCheminPhoto(), 380, 520, true, true)); postImg.setPreserveRatio(true); postImg.setSmooth(true); postImg.setFitWidth(380); postImg.setFitHeight(520); imageArea.getChildren().add(postImg); } catch (Exception ex) {}

        VBox infoPanel = new VBox(0); infoPanel.setPrefWidth(370);
        infoPanel.setStyle("-fx-background-color: " + cardColor() + "; -fx-background-radius: 0 16 16 0;");
        HBox headerBox = new HBox(10); headerBox.setAlignment(Pos.CENTER_LEFT);
        headerBox.setStyle("-fx-padding: 14 16; -fx-border-color: " + borderColor() + "; -fx-border-width: 0 0 1 0;");
        Node authorAvatar = createAvatarNode(p.getAuteur(), postDAO.getProfilePhotoPath(p.getAuteur()), 38);
        VBox authorInfo = new VBox(1);
        Label authorName = new Label(p.getAuteur()); authorName.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-text-fill: " + textColor() + ";");
        Label postDate = new Label(new SimpleDateFormat("dd MMM yyyy \u00b7 HH:mm").format(p.getDate())); postDate.setStyle("-fx-font-size: 11; -fx-text-fill: " + subtextColor() + ";");
        authorInfo.getChildren().addAll(authorName, postDate); headerBox.getChildren().addAll(authorAvatar, authorInfo);

        VBox descBox = new VBox(6); descBox.setStyle("-fx-padding: 12 16; -fx-border-color: " + borderColor() + "; -fx-border-width: 0 0 1 0;");
        Label descLabel = new Label(p.getDescription()); descLabel.setWrapText(true); descLabel.setStyle("-fx-font-size: 13.5; -fx-text-fill: " + textColor() + ";");
        descBox.getChildren().add(descLabel);

        HBox reactionsBar = new HBox(8); reactionsBar.setAlignment(Pos.CENTER_LEFT);
        reactionsBar.setStyle("-fx-padding: 10 16; -fx-border-color: " + borderColor() + "; -fx-border-width: 0 0 1 0;");
        Map<String, Integer> rc = postDAO.getReactionCounts(p.getId()); int tr = postDAO.getTotalReactions(p.getId());
        StringBuilder emojis = new StringBuilder(); for (String key : rc.keySet()) emojis.append(key);
        Label reactEmoji = new Label(emojis.toString()); reactEmoji.setStyle("-fx-font-size: 14;");
        Label reactCount = new Label(tr + " reaction" + (tr > 1 ? "s" : "")); reactCount.setStyle("-fx-font-size: 13; -fx-font-weight: bold; -fx-text-fill: " + textColor() + ";");
        List<String[]> commentsList = postDAO.getCommentsForPost(p.getId());
        Label commentsCount = new Label("\uD83D\uDCAC " + commentsList.size() + " commentaire" + (commentsList.size() > 1 ? "s" : ""));
        commentsCount.setStyle("-fx-font-size: 12; -fx-text-fill: " + subtextColor() + ";");
        Region spacer = new Region(); HBox.setHgrow(spacer, Priority.ALWAYS);
        reactionsBar.getChildren().addAll(reactEmoji, reactCount, spacer, commentsCount);

        ScrollPane commentsScroll = new ScrollPane(); commentsScroll.setFitToWidth(true);
        commentsScroll.setStyle("-fx-background-color: " + cardColor() + "; -fx-background: " + cardColor() + "; -fx-border-color: transparent;");
        VBox.setVgrow(commentsScroll, Priority.ALWAYS);
        VBox commentsList2 = new VBox(10); commentsList2.setStyle("-fx-padding: 12 16;");
        if (commentsList.isEmpty()) {
            VBox emptyState = new VBox(6); emptyState.setAlignment(Pos.CENTER); emptyState.setStyle("-fx-padding: 30 0;");
            Label emptyIcon = new Label("\uD83D\uDCAC"); emptyIcon.setStyle("-fx-font-size: 36; -fx-opacity: 0.4;");
            Label emptyText = new Label("Aucun commentaire"); emptyText.setStyle("-fx-text-fill: #999; -fx-font-size: 13;");
            emptyState.getChildren().addAll(emptyIcon, emptyText); commentsList2.getChildren().add(emptyState);
        } else {
            for (String[] c : commentsList) {
                HBox row = new HBox(10); row.setAlignment(Pos.TOP_LEFT);
                Node cav = createAvatarNode(c[0], postDAO.getProfilePhotoPath(c[0]), 34);
                VBox bubble = new VBox(2); bubble.setStyle("-fx-background-color: " + inputBg() + "; -fx-background-radius: 18; -fx-padding: 8 14;");
                Label cn = new Label(c[0]); cn.setStyle("-fx-font-size: 12; -fx-font-weight: bold; -fx-text-fill: " + textColor() + ";");
                Label ct = new Label(c[1]); ct.setStyle("-fx-font-size: 13; -fx-text-fill: " + textColor() + ";"); ct.setWrapText(true);
                bubble.getChildren().addAll(cn, ct); HBox.setHgrow(bubble, Priority.ALWAYS);
                row.getChildren().addAll(cav, bubble); commentsList2.getChildren().add(row);
            }
        }
        commentsScroll.setContent(commentsList2);

        HBox commentInputBox = new HBox(8); commentInputBox.setAlignment(Pos.CENTER_LEFT);
        commentInputBox.setStyle("-fx-padding: 10 16; -fx-border-color: " + borderColor() + "; -fx-border-width: 1 0 0 0; -fx-background-color: " + cardColor() + "; -fx-background-radius: 0 0 16 0;");
        Node myAvatar = createAvatarNode(currentUser, profilePicPath, 32);
        TextField commentField = new TextField(); commentField.setPromptText("Ajouter un commentaire...");
        commentField.setStyle("-fx-background-color: " + inputBg() + "; -fx-background-radius: 20; -fx-padding: 8 16; -fx-font-size: 13; -fx-border-color: transparent; -fx-text-fill: " + textColor() + ";");
        HBox.setHgrow(commentField, Priority.ALWAYS);
        Button sendBtn = new Button("\u27A4");
        sendBtn.setStyle("-fx-background-color: linear-gradient(to right, #1565c0, #1e88e5); -fx-text-fill: white; -fx-font-size: 13; -fx-background-radius: 50; -fx-min-width: 34; -fx-min-height: 34; -fx-max-width: 34; -fx-max-height: 34; -fx-cursor: hand;");
        sendBtn.setOnAction(e -> { String t = commentField.getText().trim(); if (!t.isEmpty()) { postDAO.addComment(p.getId(), currentUser, t); commentField.clear(); refreshAll(); d.close(); showFullPost(p); } });
        commentField.setOnAction(e -> sendBtn.fire());
        commentInputBox.getChildren().addAll(myAvatar, commentField, sendBtn);

        infoPanel.getChildren().addAll(headerBox, descBox, reactionsBar, commentsScroll, commentInputBox);
        mainLayout.getChildren().addAll(imageArea, infoPanel);
        DialogPane dp = d.getDialogPane(); dp.setContent(mainLayout); dp.setStyle("-fx-background-color: transparent; -fx-padding: 0;");
        dp.getButtonTypes().add(ButtonType.CLOSE); Node closeNode = dp.lookupButton(ButtonType.CLOSE); if (closeNode != null) { closeNode.setManaged(false); closeNode.setVisible(false); }
        d.setOnShown(e -> { if (dp.getScene() != null) dp.getScene().setFill(Color.TRANSPARENT); });
        d.showAndWait();
    }

    // ==================== COMMENTS MANAGEMENT ====================
    private void showComments(Post p) {
        Dialog<Void> d = new Dialog<>(); d.setTitle("Commentaires"); d.setHeaderText(null);
        VBox mainContainer = new VBox(0);
        mainContainer.setStyle("-fx-background-color: " + cardColor() + "; -fx-background-radius: 20; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.25), 30, 0, 0, 8);");
        mainContainer.setPrefWidth(460); mainContainer.setPrefHeight(520);
        HBox topBanner = new HBox(12); topBanner.setAlignment(Pos.CENTER_LEFT);
        topBanner.setStyle("-fx-background-color: linear-gradient(to bottom right, #1565c0, #1e88e5); -fx-background-radius: 20 20 0 0; -fx-padding: 18 22;");
        StackPane iconBg = new StackPane(); iconBg.setStyle("-fx-background-color: rgba(255,255,255,0.2); -fx-background-radius: 50; -fx-min-width: 44; -fx-min-height: 44; -fx-max-width: 44; -fx-max-height: 44;");
        Label chatIcon = new Label("\uD83D\uDCAC"); chatIcon.setStyle("-fx-font-size: 20;"); iconBg.getChildren().add(chatIcon);
        VBox titleArea = new VBox(2);
        Label titleLbl = new Label("Gestion des commentaires"); titleLbl.setStyle("-fx-text-fill: white; -fx-font-size: 17; -fx-font-weight: bold;");
        List<String[]> cl = postDAO.getCommentsForPost(p.getId());
        Label countLbl = new Label(cl.size() + " commentaire" + (cl.size() > 1 ? "s" : "")); countLbl.setStyle("-fx-text-fill: rgba(255,255,255,0.8); -fx-font-size: 12;");
        titleArea.getChildren().addAll(titleLbl, countLbl);
        Region topSpacer = new Region(); HBox.setHgrow(topSpacer, Priority.ALWAYS);
        Button closeTopBtn = new Button("\u2715"); closeTopBtn.setStyle("-fx-background-color: rgba(255,255,255,0.2); -fx-text-fill: white; -fx-font-size: 13; -fx-font-weight: bold; -fx-background-radius: 50; -fx-min-width: 32; -fx-min-height: 32; -fx-cursor: hand;");
        closeTopBtn.setOnAction(e -> d.close());
        topBanner.getChildren().addAll(iconBg, titleArea, topSpacer, closeTopBtn);

        ScrollPane scrollPane = new ScrollPane(); scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: " + cardColor() + "; -fx-background: " + cardColor() + "; -fx-border-color: transparent;");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        VBox commentList = new VBox(4); commentList.setStyle("-fx-padding: 12 8;");
        List<CheckBox> cbs = new ArrayList<>();
        if (cl.isEmpty()) {
            VBox emptyState = new VBox(8); emptyState.setAlignment(Pos.CENTER); emptyState.setStyle("-fx-padding: 40 0;");
            Label emptyIcon = new Label("\uD83D\uDCAC"); emptyIcon.setStyle("-fx-font-size: 42; -fx-opacity: 0.3;");
            Label emptyText = new Label("Aucun commentaire"); emptyText.setStyle("-fx-text-fill: #aaa; -fx-font-size: 15; -fx-font-weight: bold;");
            emptyState.getChildren().addAll(emptyIcon, emptyText); commentList.getChildren().add(emptyState);
        } else {
            for (int i = 0; i < cl.size(); i++) {
                String[] c = cl.get(i);
                HBox commentCard = new HBox(10); commentCard.setAlignment(Pos.CENTER_LEFT);
                commentCard.setStyle("-fx-background-color: " + inputBg() + "; -fx-background-radius: 14; -fx-padding: 10 14; -fx-border-color: transparent; -fx-border-radius: 14; -fx-border-width: 2;");
                CheckBox cx = new CheckBox(); cx.setStyle("-fx-cursor: hand;"); cbs.add(cx);
                final HBox cardRef = commentCard;
                cx.selectedProperty().addListener((obs, ov, nv) -> {
                    if (nv) cardRef.setStyle("-fx-background-color: #fff5f5; -fx-background-radius: 14; -fx-padding: 10 14; -fx-border-color: #ef5350; -fx-border-radius: 14; -fx-border-width: 2;");
                    else cardRef.setStyle("-fx-background-color: " + inputBg() + "; -fx-background-radius: 14; -fx-padding: 10 14; -fx-border-color: transparent; -fx-border-radius: 14; -fx-border-width: 2;");
                });
                Node cAvatar = createAvatarNode(c[0], postDAO.getProfilePhotoPath(c[0]), 36);
                VBox commentContent = new VBox(1);
                Label authorLbl = new Label(c[0]); authorLbl.setStyle("-fx-font-size: 12; -fx-font-weight: bold; -fx-text-fill: " + textColor() + ";");
                Label textLbl = new Label(c[1]); textLbl.setStyle("-fx-font-size: 13; -fx-text-fill: " + textColor() + ";"); textLbl.setWrapText(true);
                commentContent.getChildren().addAll(authorLbl, textLbl); HBox.setHgrow(commentContent, Priority.ALWAYS);
                commentCard.getChildren().addAll(cx, cAvatar, commentContent);
                commentCard.setOnMouseClicked(e -> cx.setSelected(!cx.isSelected()));
                commentList.getChildren().add(commentCard);
            }
        }
        scrollPane.setContent(commentList);

        HBox bottomBar = new HBox(10); bottomBar.setAlignment(Pos.CENTER);
        bottomBar.setStyle("-fx-padding: 14 20; -fx-border-color: " + borderColor() + "; -fx-border-width: 1 0 0 0; -fx-background-color: " + cardColor() + "; -fx-background-radius: 0 0 20 20;");
        Label selectionLabel = new Label("0 selectionne(s)"); selectionLabel.setStyle("-fx-text-fill: #999; -fx-font-size: 12;");
        for (CheckBox cb : cbs) {
            cb.selectedProperty().addListener((obs, ov, nv) -> {
                long count = cbs.stream().filter(CheckBox::isSelected).count();
                selectionLabel.setText(count + " selectionne(s)");
                selectionLabel.setStyle(count > 0 ? "-fx-text-fill: #e53935; -fx-font-size: 12; -fx-font-weight: bold;" : "-fx-text-fill: #999; -fx-font-size: 12;");
            });
        }
        Button selectAllBtn = new Button("Tout selectionner");
        selectAllBtn.setStyle("-fx-background-color: " + inputBg() + "; -fx-text-fill: #1565c0; -fx-font-size: 12; -fx-font-weight: bold; -fx-background-radius: 10; -fx-padding: 8 14; -fx-cursor: hand;");
        selectAllBtn.setOnAction(e -> { boolean all = cbs.stream().allMatch(CheckBox::isSelected); cbs.forEach(cb -> cb.setSelected(!all)); });
        Region bottomSpacer = new Region(); HBox.setHgrow(bottomSpacer, Priority.ALWAYS);
        Button deleteSelBtn = new Button("\uD83D\uDDD1  Supprimer");
        deleteSelBtn.setStyle("-fx-background-color: linear-gradient(to right, #e53935, #ef5350); -fx-text-fill: white; -fx-font-size: 13; -fx-font-weight: bold; -fx-background-radius: 10; -fx-padding: 8 20; -fx-cursor: hand;");
        deleteSelBtn.setOnAction(e -> {
            boolean any = false;
            for (int i = 0; i < cbs.size(); i++) { if (cbs.get(i).isSelected()) { any = true; String[] c = cl.get(i); postDAO.deleteComment(p.getId(), c[0], c[1]); } }
            if (any) { refreshAll(); d.close(); showComments(p); }
        });
        bottomBar.getChildren().addAll(selectionLabel, selectAllBtn, bottomSpacer, deleteSelBtn);
        mainContainer.getChildren().addAll(topBanner, scrollPane, bottomBar);
        DialogPane dp = d.getDialogPane(); dp.setContent(mainContainer); dp.setStyle("-fx-background-color: transparent; -fx-padding: 0;");
        dp.getButtonTypes().add(ButtonType.CLOSE); Node closeNode = dp.lookupButton(ButtonType.CLOSE); if (closeNode != null) { closeNode.setManaged(false); closeNode.setVisible(false); }
        d.setOnShown(e -> { if (dp.getScene() != null) dp.getScene().setFill(Color.TRANSPARENT); });
        d.showAndWait();
    }

    // ==================== CHANGE USERNAME ====================
    private void changeUserName() {
        Dialog<String> dialog = new Dialog<>(); dialog.setTitle("Changer le nom");
        VBox mc = new VBox(0); mc.setStyle("-fx-background-color: linear-gradient(to bottom right, #1e88e5, #1565c0); -fx-background-radius: 20; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 25, 0, 0, 8);"); mc.setPrefWidth(420);
        HBox hb = new HBox(); hb.setAlignment(Pos.CENTER_RIGHT); hb.setStyle("-fx-padding: 12 16 0 16;");
        Button clb = new Button("\u2715"); clb.setStyle("-fx-background-color: rgba(255,255,255,0.2); -fx-text-fill: white; -fx-font-size: 14; -fx-font-weight: bold; -fx-background-radius: 50; -fx-min-width: 32; -fx-min-height: 32; -fx-cursor: hand;"); clb.setOnAction(e -> dialog.close()); hb.getChildren().add(clb);
        Label il = new Label("\u270F\uFE0F"); il.setStyle("-fx-font-size: 40; -fx-padding: 0 0 5 0;"); il.setAlignment(Pos.CENTER);
        Label tl = new Label("Modifier ton nom"); tl.setStyle("-fx-text-fill: white; -fx-font-size: 22; -fx-font-weight: bold;");
        Label stl = new Label("Choisis un nouveau nom d'utilisateur unique"); stl.setStyle("-fx-text-fill: rgba(255,255,255,0.8); -fx-font-size: 13;");
        VBox fc = new VBox(12); fc.setStyle("-fx-background-color: white; -fx-background-radius: 16; -fx-padding: 24;");
        HBox cnb = new HBox(8); cnb.setAlignment(Pos.CENTER_LEFT);
        Label ci = new Label("\uD83D\uDC64"); ci.setStyle("-fx-font-size: 16;");
        Label cnl = new Label("Nom actuel : "); cnl.setStyle("-fx-text-fill: #65676b; -fx-font-size: 13;");
        Label cnv = new Label(currentUser); cnv.setStyle("-fx-text-fill: #1a1a2e; -fx-font-size: 13; -fx-font-weight: bold;"); cnb.getChildren().addAll(ci, cnl, cnv);
        Label inl = new Label("Nouveau nom"); inl.setStyle("-fx-text-fill: #444; -fx-font-size: 12; -fx-font-weight: bold;");
        TextField nf = new TextField(currentUser); nf.setPromptText("Entrez votre nouveau nom..."); nf.setStyle("-fx-background-color: #f0f2f5; -fx-background-radius: 12; -fx-border-color: #e4e6eb; -fx-border-radius: 12; -fx-padding: 12 16; -fx-font-size: 14;");
        Label cc = new Label(currentUser.length() + " / 15"); cc.setStyle("-fx-text-fill: #999; -fx-font-size: 11;"); cc.setAlignment(Pos.CENTER_RIGHT);
        Label el = new Label(""); el.setStyle("-fx-text-fill: #e53935; -fx-font-size: 12; -fx-font-weight: bold;"); el.setVisible(false); el.setManaged(false); el.setWrapText(true);
        Button cfb = new Button("\u2713  Confirmer le changement"); cfb.setStyle("-fx-background-color: linear-gradient(to right, #1e88e5, #1565c0); -fx-text-fill: white; -fx-font-size: 14; -fx-font-weight: bold; -fx-background-radius: 12; -fx-padding: 12 24; -fx-cursor: hand;"); cfb.setMaxWidth(Double.MAX_VALUE); cfb.setDisable(true);
        Button cab = new Button("Annuler"); cab.setStyle("-fx-background-color: transparent; -fx-text-fill: #65676b; -fx-font-size: 13; -fx-cursor: hand;"); cab.setMaxWidth(Double.MAX_VALUE); cab.setAlignment(Pos.CENTER); cab.setOnAction(e -> dialog.close());
        nf.textProperty().addListener((obs, ov, nv) -> {
            String tr2 = nv.trim(); int len = tr2.length(); cc.setText(len + " / 15");
            boolean err = false; StringBuilder em = new StringBuilder();
            if (len > 15) { err = true; em.append("Max 15 caracteres !"); }
            if (tr2.matches(".*\\d.*")) { if (err) em.append("\n"); err = true; em.append("Pas de chiffres !"); }
            if (err) { el.setText(em.toString()); el.setVisible(true); el.setManaged(true); cfb.setDisable(true); }
            else { el.setVisible(false); el.setManaged(false); cfb.setDisable(tr2.isEmpty() || tr2.equals(currentUser)); }
        });
        cfb.setOnAction(e -> { String tr2 = nf.getText().trim(); if (tr2.length() <= 15 && !tr2.matches(".*\\d.*") && !tr2.isEmpty()) { String old = currentUser; currentUser = tr2; nameLabel.setText(currentUser); postDAO.updateUsername(old, currentUser); postDAO.updatePostsAuthor(old, currentUser); refreshAll(); dialog.close(); showSuccessDialog("Nom change en : " + currentUser); } });
        HBox ccb = new HBox(cc); ccb.setAlignment(Pos.CENTER_RIGHT);
        fc.getChildren().addAll(cnb, new Separator(), inl, nf, ccb, el, cfb, cab);
        VBox hco = new VBox(4, il, tl, stl); hco.setAlignment(Pos.CENTER); hco.setStyle("-fx-padding: 0 24 20 24;");
        VBox fw = new VBox(fc); fw.setStyle("-fx-padding: 0 16 20 16;");
        mc.getChildren().addAll(hb, hco, fw);
        DialogPane dp = dialog.getDialogPane(); dp.setContent(mc); dp.setStyle("-fx-background-color: transparent; -fx-padding: 0;");
        dp.getButtonTypes().add(ButtonType.CLOSE); Node cln = dp.lookupButton(ButtonType.CLOSE); if (cln != null) { cln.setManaged(false); cln.setVisible(false); }
        dialog.setOnShown(e -> { if (dp.getScene() != null) dp.getScene().setFill(Color.TRANSPARENT); nf.requestFocus(); nf.selectAll(); });
        dialog.showAndWait();
    }

    // ==================== SUCCESS DIALOG ====================
    private void showSuccessDialog(String message) {
        Dialog<Void> d = new Dialog<>(); d.setTitle("Succes");
        VBox mc = new VBox(0); mc.setStyle("-fx-background-color: linear-gradient(to bottom right, #1e88e5, #1565c0); -fx-background-radius: 20; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 25, 0, 0, 8);"); mc.setPrefWidth(380); mc.setAlignment(Pos.CENTER);
        Label il = new Label("\u2705"); il.setStyle("-fx-font-size: 48; -fx-padding: 20 0 10 0;");
        Label tl = new Label("Succes !"); tl.setStyle("-fx-text-fill: white; -fx-font-size: 22; -fx-font-weight: bold;");
        Label ml = new Label(message); ml.setStyle("-fx-text-fill: rgba(255,255,255,0.9); -fx-font-size: 14; -fx-padding: 8 24 20 24;"); ml.setWrapText(true); ml.setAlignment(Pos.CENTER);
        Button ok = new Button("OK"); ok.setStyle("-fx-background-color: white; -fx-text-fill: #1565c0; -fx-font-size: 14; -fx-font-weight: bold; -fx-background-radius: 12; -fx-padding: 10 60; -fx-cursor: hand;");
        ok.setOnAction(e -> d.close());
        VBox sp = new VBox(); sp.setStyle("-fx-padding: 0 0 20 0;");
        mc.getChildren().addAll(il, tl, ml, ok, sp);
        DialogPane dp = d.getDialogPane(); dp.setContent(mc); dp.setStyle("-fx-background-color: transparent; -fx-padding: 0;");
        dp.getButtonTypes().add(ButtonType.CLOSE); Node cn = dp.lookupButton(ButtonType.CLOSE); if (cn != null) { cn.setManaged(false); cn.setVisible(false); }
        d.setOnShown(e -> { if (dp.getScene() != null) dp.getScene().setFill(Color.TRANSPARENT); });
        d.showAndWait();
    }

    private void showAlert(String title, String message) { Alert a = new Alert(Alert.AlertType.INFORMATION); a.setTitle(title); a.setContentText(message); a.show(); }
}
