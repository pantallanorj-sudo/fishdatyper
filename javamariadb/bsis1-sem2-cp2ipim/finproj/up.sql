-- 1. Create the Database
CREATE DATABASE IF NOT EXISTS typing_game;
USE typing_game;

CREATE TABLE IF NOT EXISTS Players (
    UserID INT AUTO_INCREMENT PRIMARY KEY,
    Username VARCHAR(50) UNIQUE NOT NULL,
    PasswordHash VARCHAR(255) NOT NULL
);

-- -- 2. Users Table: Core account and persistence data
-- CREATE TABLE IF NOT EXISTS users (
--     user_id INT AUTO_INCREMENT PRIMARY KEY,
--     username VARCHAR(50) UNIQUE NOT NULL,
--     password_hash VARCHAR(255) NOT NULL,
--     gold INT DEFAULT 0,
--     -- Map Persistence
--     last_x_pos INT DEFAULT 0,
--     last_y_pos INT DEFAULT 0,
--     -- Stats
--     highest_wpm DOUBLE DEFAULT 0.0,
--     max_survival_time INT DEFAULT 0, -- in seconds
-- );
--
-- -- 3. Ponds Table: Track pond costs and unlock status
-- CREATE TABLE IF NOT EXISTS ponds (
--     pond_id INT AUTO_INCREMENT PRIMARY KEY,
--     pond_name VARCHAR(50) NOT NULL,
--     unlock_cost INT DEFAULT 0
-- );
--
-- -- 4. User_Ponds Table: Which ponds the user has purchased
-- CREATE TABLE IF NOT EXISTS user_unlocks (
--     user_id INT,
--     pond_id INT,
--     PRIMARY KEY (user_id, pond_id),
--     FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
--     FOREIGN KEY (pond_id) REFERENCES ponds(pond_id)
-- );
--
-- -- 5. Organisms Table: The Bestiary definitions
-- CREATE TABLE IF NOT EXISTS organisms (
--     organism_id INT AUTO_INCREMENT PRIMARY KEY,
--     pond_id INT,
--     species_name VARCHAR(50),
--     rarity_weight DOUBLE, -- e.g., 0.50 for 50%
--     ascii_art TEXT,
--     char_length INT,
--     FOREIGN KEY (pond_id) REFERENCES ponds(pond_id)
-- );
--
-- -- 6. Bestiary Progress: Tracking kills per user per fish
-- CREATE TABLE IF NOT EXISTS user_bestiary (
--     user_id INT,
--     organism_id INT,
--     kill_count INT DEFAULT 0,
--     PRIMARY KEY (user_id, organism_id),
--     FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
--     FOREIGN KEY (organism_id) REFERENCES organisms(organism_id)
-- );
--
-- ---
-- -- SEEDING DATA
-- ---
--
-- -- Seed Ponds
-- INSERT INTO ponds (pond_name, unlock_cost) VALUES 
-- ('Shallow Creek', 0),    -- Starting Pond
-- ('Coral Reef', 100),     -- Locked
-- ('Abyssal Trench', 100); -- Locked
--
-- -- Seed Admin User (Password is '1234' - should be hashed by your Java app logic)
-- INSERT INTO Players (Username, PasswordHash) VALUES ('admin', '12345678');
--
-- -- Automatically unlock the first pond for admin
-- INSERT INTO user_unlocks (user_id, pond_id) VALUES (1, 1);
--
-- -- Seed Organisms (Example for Pond 1)
-- -- Repeat this pattern for all 15 organisms (5 per pond)
-- INSERT INTO organisms (pond_id, species_name, rarity_weight, char_length) VALUES 
-- (1, 'Minnow', 0.50, 3),
-- (1, 'Bass', 0.25, 4),
-- (1, 'Salmon', 0.125, 5),
-- (1, 'Sturgeon', 0.0625, 6),
-- (1, 'Ancient Eel', 0.03, 7);
--
