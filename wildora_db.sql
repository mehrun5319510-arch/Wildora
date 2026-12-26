-- phpMyAdmin SQL Dump
-- version 5.2.3
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Dec 26, 2026 at 01:02 PM
-- Server version: 10.11.20-MariaDB
-- PHP Version: 8.6.1

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `wildora_db`
--

-- --------------------------------------------------------

--
-- Table structure for table `animals`
--

CREATE TABLE `animals` (
  `id` int(11) NOT NULL,
  `name` varchar(100) NOT NULL,
  `species` varchar(100) DEFAULT NULL,
  `food` varchar(100) DEFAULT NULL,
  `status` varchar(100) DEFAULT NULL,
  `location` varchar(150) DEFAULT NULL,
  `age` varchar(50) DEFAULT NULL,
  `habitat` varchar(150) DEFAULT NULL,
  `condition_status` varchar(100) DEFAULT NULL,
  `priority` varchar(30) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci;

--
-- Dumping data for table `animals`
--

INSERT INTO `animals` (`id`, `name`, `species`, `food`, `status`, `location`, `age`, `habitat`, `condition_status`, `priority`) VALUES
(101, 'Simba', 'Lion', 'Carnivore', 'Healthy', NULL, '23', 'Forest', NULL, NULL),
(102, 'ELephant', 'Elephant', 'Herbivore', 'Healthy', NULL, '22', 'forest', NULL, NULL),
(104, 'tiger', 'Tiger', 'Carnivore', 'Healthy', NULL, 'Not specified', 'forest', NULL, NULL),
(105, 'fox', 'Fox', 'Omnivore', 'Injured', NULL, '20', 'forest', NULL, NULL);

-- --------------------------------------------------------

--
-- Table structure for table `rescue_records`
--

CREATE TABLE `rescue_records` (
  `rescue_id` varchar(20) NOT NULL,
  `animal_name` varchar(100) NOT NULL,
  `species` varchar(100) DEFAULT NULL,
  `condition_status` varchar(100) DEFAULT NULL,
  `rescue_location` varchar(255) DEFAULT NULL,
  `rescue_date` timestamp NULL DEFAULT current_timestamp(),
  `priority` varchar(20) DEFAULT 'Medium',
  `status` varchar(30) DEFAULT 'Pending'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci;

--
-- Dumping data for table `rescue_records`
--

INSERT INTO `rescue_records` (`rescue_id`, `animal_name`, `species`, `condition_status`, `rescue_location`, `rescue_date`, `priority`, `status`) VALUES
('R1001', 'Deer', 'Deer', 'injured', 'islambad', '2026-12-20 16:56:47', 'High', 'Pending'),
('R1002', 'Elephant', 'Elephant', 'injured', 'islmabd', '2026-12-21 07:34:30', 'Critical', 'Under Treatment');

--
-- Indexes for dumped tables
--

--
-- Indexes for table `animals`
--
ALTER TABLE `animals`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `rescue_records`
--
ALTER TABLE `rescue_records`
  ADD PRIMARY KEY (`rescue_id`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `animals`
--
ALTER TABLE `animals`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=106;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
