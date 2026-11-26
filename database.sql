DROP DATABASE IF EXISTS caffe_upnormal;
CREATE DATABASE caffe_upnormal;
USE caffe_upnormal;

CREATE TABLE menu (
    id       INT AUTO_INCREMENT PRIMARY KEY,
    nama     VARCHAR(100) NOT NULL,
    kategori VARCHAR(30)  NOT NULL,
    harga    INT          NOT NULL,
    stok     INT          NOT NULL
);

INSERT INTO menu (nama, kategori, harga, stok) VALUES
('Kopi Susu Upnormal', 'Kopi',     22000, 30),
('Americano',          'Kopi',     20000, 25),
('Matcha Latte',       'Non-Kopi', 27000, 15),
('Indomie Upnormal',   'Makanan',  18000, 40),
('Kentang Goreng',     'Snack',    15000, 30);