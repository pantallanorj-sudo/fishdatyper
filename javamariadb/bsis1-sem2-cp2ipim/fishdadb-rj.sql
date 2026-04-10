-- =====================================================
-- 1. REFERENCE TABLES
-- =====================================================

CREATE TABLE FishRarity (
	RarityID INT PRIMARY KEY NOT NULL,
	Rarity VARCHAR(15) NOT NULL,
	SpawnRate FLOAT NOT NULL DEFAULT 0
);

INSERT INTO FishRarity (RarityID, Rarity, SpawnRate) VALUES 
	(1, 'Common', 0), (2, 'Uncommon', 0), (3, 'Rare', 0), 
	(4, 'Epic', 0), (5, 'Legendary', 0);

CREATE TABLE FishArts (
	FishArtID INT PRIMARY KEY NOT NULL,
	AsciiHead VARCHAR(15) NOT NULL,
	AsciiTail VARCHAR(15) NOT NULL
);

CREATE TABLE Words (
	WordID INT AUTO_INCREMENT PRIMARY KEY NOT NULL,
	WordText VARCHAR(12) DEFAULT NULL
);

-- =====================================================
-- 2. CORE TABLES
-- =====================================================

CREATE TABLE Users (
	UserID INT AUTO_INCREMENT PRIMARY KEY NOT NULL,
	UserName VARCHAR(60) DEFAULT NULL,
	PasswordHash VARCHAR(255) DEFAULT NULL,
	Gold INT DEFAULT 0,
	LastMapRow INT DEFAULT NULL,
	LastMapColumn INT DEFAULT NULL
);

CREATE TABLE Ponds (
	PondID INT AUTO_INCREMENT PRIMARY KEY NOT NULL,
	PondName VARCHAR(100) DEFAULT NULL,
	PondCost INT DEFAULT NULL,
	PondSymbol VARCHAR(1) DEFAULT NULL,
	PondType VARCHAR(20) DEFAULT NULL
);

CREATE TABLE Fishes (
	FishID INT AUTO_INCREMENT PRIMARY KEY NOT NULL,
	FishName VARCHAR(100) DEFAULT NULL,
	PondID INT DEFAULT NULL,
	CoinsReward INT DEFAULT NULL,
	FishArtID INT DEFAULT NULL,
	RarityID INT DEFAULT NULL,
	FOREIGN KEY (PondID) REFERENCES Ponds(PondID),
	FOREIGN KEY (FishArtID) REFERENCES FishArts(FishArtID),
	FOREIGN KEY (RarityID) REFERENCES FishRarity(RarityID)
);

-- =====================================================
-- 3. JUNCTION & ACTIVITY TABLES
-- =====================================================

CREATE TABLE UserPonds (
	UserID INT NOT NULL,
	PondID INT NOT NULL,
	PRIMARY KEY (UserID, PondID),
	FOREIGN KEY (UserID) REFERENCES Users(UserID),
	FOREIGN KEY (PondID) REFERENCES Ponds(PondID)
);

CREATE TABLE DiscoveredFishes (
	UserID INT NOT NULL,
	FishID INT NOT NULL,
	KillCount INT DEFAULT 0,
	PRIMARY KEY (UserID, FishID),
	FOREIGN KEY (UserID) REFERENCES Users(UserID),
	FOREIGN KEY (FishID) REFERENCES Fishes(FishID)
);

CREATE TABLE ScorePerGame (
	ScoreID INT AUTO_INCREMENT PRIMARY KEY NOT NULL,
	UserID INT DEFAULT NULL,
	PondID INT DEFAULT NULL,
	WordPerMinute FLOAT DEFAULT NULL,
	SurvivalTime TIME DEFAULT NULL,
	FishesCaught INT DEFAULT 0,
	GoldEarned INT DEFAULT 0,
	Waves INT DEFAULT 0,
	FOREIGN KEY (UserID) REFERENCES Users(UserID),
	FOREIGN KEY (PondID) REFERENCES Ponds(PondID)
);

