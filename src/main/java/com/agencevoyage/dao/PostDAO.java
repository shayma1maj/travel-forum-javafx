package com.agencevoyage.dao;

import com.agencevoyage.model.Post;
import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PostDAO {

    public void ajouterPost(Post post) {
        String sql = "INSERT INTO posts (auteur, description, chemin_photo, likes, date_creation) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, post.getAuteur());
            pstmt.setString(2, post.getDescription());
            pstmt.setString(3, post.getCheminPhoto());
            pstmt.setInt(4, post.getLikes());
            pstmt.setTimestamp(5, new Timestamp(post.getDate().getTime()));
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<Post> getAllPosts() {
        List<Post> posts = new ArrayList<>();
        String sql = "SELECT * FROM posts ORDER BY date_creation DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                posts.add(new Post(
                    rs.getInt("id"),
                    rs.getString("auteur"),
                    rs.getString("description"),
                    rs.getString("chemin_photo"),
                    rs.getInt("likes"),
                    rs.getTimestamp("date_creation")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return posts;
    }

    // ===================== RECHERCHE & FILTRES =====================

    public List<Post> searchPosts(String keyword, String dateFrom, String dateTo, int minLikes, String sortBy) {
        List<Post> posts = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM posts WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND (description LIKE ? OR auteur LIKE ?)");
            params.add("%" + keyword.trim() + "%");
            params.add("%" + keyword.trim() + "%");
        }
        if (dateFrom != null && !dateFrom.trim().isEmpty()) {
            sql.append(" AND date_creation >= ?");
            params.add(dateFrom.trim() + " 00:00:00");
        }
        if (dateTo != null && !dateTo.trim().isEmpty()) {
            sql.append(" AND date_creation <= ?");
            params.add(dateTo.trim() + " 23:59:59");
        }
        if (minLikes > 0) {
            sql.append(" AND likes >= ?");
            params.add(minLikes);
        }

        if ("likes_desc".equals(sortBy)) {
            sql.append(" ORDER BY likes DESC");
        } else if ("likes_asc".equals(sortBy)) {
            sql.append(" ORDER BY likes ASC");
        } else if ("date_asc".equals(sortBy)) {
            sql.append(" ORDER BY date_creation ASC");
        } else {
            sql.append(" ORDER BY date_creation DESC");
        }

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                Object param = params.get(i);
                if (param instanceof String) pstmt.setString(i + 1, (String) param);
                else if (param instanceof Integer) pstmt.setInt(i + 1, (Integer) param);
            }
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                posts.add(new Post(
                    rs.getInt("id"),
                    rs.getString("auteur"),
                    rs.getString("description"),
                    rs.getString("chemin_photo"),
                    rs.getInt("likes"),
                    rs.getTimestamp("date_creation")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return posts;
    }

    // ===================== REACTIONS EMOJI =====================

    public void addOrUpdateReaction(int postId, String username, String reactionType) {
        String sql = "INSERT INTO reactions (post_id, username, reaction_type) VALUES (?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE reaction_type = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, postId);
            pstmt.setString(2, username);
            pstmt.setString(3, reactionType);
            pstmt.setString(4, reactionType);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void removeReaction(int postId, String username) {
        String sql = "DELETE FROM reactions WHERE post_id = ? AND username = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, postId);
            pstmt.setString(2, username);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public String getUserReaction(int postId, String username) {
        String sql = "SELECT reaction_type FROM reactions WHERE post_id = ? AND username = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, postId);
            pstmt.setString(2, username);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getString("reaction_type");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public Map<String, Integer> getReactionCounts(int postId) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        String sql = "SELECT reaction_type, COUNT(*) as cnt FROM reactions WHERE post_id = ? GROUP BY reaction_type";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, postId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                counts.put(rs.getString("reaction_type"), rs.getInt("cnt"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return counts;
    }

    public int getTotalReactions(int postId) {
        String sql = "SELECT COUNT(*) as cnt FROM reactions WHERE post_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, postId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getInt("cnt");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // ===================== STATISTIQUES DU PROFIL =====================

    public Map<String, Integer> getPostsPerMonth(String username) {
        Map<String, Integer> data = new LinkedHashMap<>();
        String sql = "SELECT DATE_FORMAT(date_creation, '%Y-%m') as mois, COUNT(*) as cnt " +
                     "FROM posts WHERE auteur = ? GROUP BY mois ORDER BY mois ASC LIMIT 12";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                data.put(rs.getString("mois"), rs.getInt("cnt"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return data;
    }

    public int getTotalLikesReceived(String username) {
        String sql = "SELECT COALESCE(SUM(likes), 0) as total FROM posts WHERE auteur = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getInt("total");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public int getTotalReactionsReceived(String username) {
        String sql = "SELECT COUNT(*) as cnt FROM reactions r JOIN posts p ON r.post_id = p.id WHERE p.auteur = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getInt("cnt");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public int getTotalCommentsReceived(String username) {
        String sql = "SELECT COUNT(*) as cnt FROM comments c JOIN posts p ON c.post_id = p.id WHERE p.auteur = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getInt("cnt");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public int getPostCount(String username) {
        String sql = "SELECT COUNT(*) as cnt FROM posts WHERE auteur = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getInt("cnt");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public Map<String, Integer> getReactionBreakdownForUser(String username) {
        Map<String, Integer> data = new LinkedHashMap<>();
        String sql = "SELECT r.reaction_type, COUNT(*) as cnt FROM reactions r " +
                     "JOIN posts p ON r.post_id = p.id WHERE p.auteur = ? GROUP BY r.reaction_type";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                data.put(rs.getString("reaction_type"), rs.getInt("cnt"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return data;
    }

    // ===================== EXISTING METHODS =====================

    public void modifierPost(Post post) {
        String sql = "UPDATE posts SET description = ?, chemin_photo = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, post.getDescription());
            pstmt.setString(2, post.getCheminPhoto());
            pstmt.setInt(3, post.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void supprimerPost(int id) {
        String sql = "DELETE FROM posts WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void likePost(int id) {
        String sql = "UPDATE posts SET likes = likes + 1 WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void addComment(int postId, String auteur, String contenu) {
        String sql = "INSERT INTO comments (post_id, auteur, contenu) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, postId);
            pstmt.setString(2, auteur);
            pstmt.setString(3, contenu);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<String[]> getCommentsForPost(int postId) {
        List<String[]> comments = new ArrayList<>();
        String sql = "SELECT auteur, contenu FROM comments WHERE post_id = ? ORDER BY date_commentaire ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, postId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                comments.add(new String[]{rs.getString("auteur"), rs.getString("contenu")});
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return comments;
    }

    public void deleteComment(int postId, String auteur, String contenu) {
        String sql = "DELETE FROM comments WHERE post_id = ? AND auteur = ? AND contenu = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, postId);
            pstmt.setString(2, auteur);
            pstmt.setString(3, contenu);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public String getCurrentUsername() {
        String sql = "SELECT username FROM users LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getString("username");
        } catch (SQLException e) { e.printStackTrace(); }
        return "Chaima";
    }

    public String getProfilePhotoPath(String username) {
        String sql = "SELECT profile_photo_path FROM users WHERE username = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getString("profile_photo_path");
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public void updateProfilePhoto(String username, String photoPath) {
        String sql = "UPDATE users SET profile_photo_path = ? WHERE username = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, photoPath);
            pstmt.setString(2, username);
            pstmt.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void updateUsername(String oldUsername, String newUsername) {
        String sql = "UPDATE users SET username = ? WHERE username = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, newUsername);
            pstmt.setString(2, oldUsername);
            pstmt.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void updatePostsAuthor(String oldName, String newName) {
        String sql = "UPDATE posts SET auteur = ? WHERE auteur = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, newName);
            pstmt.setString(2, oldName);
            pstmt.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }
}
