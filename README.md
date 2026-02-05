# member-shop

會員制購物管理系統 (Member Shop System)

系統採用 MVC (Model-View-Controller) 架構設計，並整合了資料庫進行會員、商品及訂單的完整管理。

開發語言：Java 11+

圖形介面：Java Swing (GridBagLayout, BorderLayout)

資料庫：MySQL (JDBC 連線)

架構模式：DAO (Data Access Object) + Service 層級切分

主要功能

1. 會員功能 (Member Features)

登入/註冊：新帳號預設等級為 BRONZE。

即時餘額顯示：登入後可查看個人餘額與系統即時時間。

購物車系統：雙擊商品即可加入購物車，支援一鍵清空與結帳。

歷史訂單：隨時查詢個人消費紀錄。

2. 管理員功能 (Admin Features)

商品管理：新增、刪除、修改商品價格與庫存。

會員管理：查看所有已註冊會員。

等級調整：可將會員從 BRONZE 調整為 GOLD/SILVER。

帳號維護：刪除違規帳號（具備防管理員自我刪除保護）。
