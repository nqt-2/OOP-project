# Danh sách các vấn đề cần sửa (Code Audit TODO)

Dưới đây là danh sách các lỗi và điểm cần tối ưu được tìm thấy trong đợt kiểm tra mã nguồn (Code Audit) của dự án **Gunny Reloaded**.

---

## Đã hoàn thành (Done)

- [x] **1. Đổi lượt trước khi đạn rơi xuống & đạn bay ra ngoài bản đồ không tự hủy** (`GameWorld.java:L104-125`, `ProjectilePlayerHandler.java:L73-79`, `GameScreen.java:L153`)
  - **Mô tả:** Khi người chơi bắn, `playerTimer` đặt về `-1` khiến frame tiếp theo chuyển lượt ngay lập tức khi đạn còn đang bay. Ngoài ra đạn bay ra khỏi rìa trái/phải/dưới bản đồ phải chờ hết 7s mới biến mất.
  - **Đã sửa:** Chờ `projectilePlayerHandler.isAllProjectilesDestroyed()` mới chuyển lượt và hủy đạn ngay khi vượt ra ngoài rìa trái, phải hoặc đáy bản đồ.

---

## Cấp bách - Cần sửa ngay (Must Fix)

- [x] **2. Giữ phím SPACE khi vừa hết giờ làm tự động bắn mất lượt ở vòng tiếp theo** (`Player.java:L65-78`, `GameWorld.java:L104-114`)
  - **Hiện trạng:** Người chơi giữ `SPACE` để gồng lực bắn và nhả `SPACE` để bắn.
  - **Vấn đề:** Nếu người chơi bắt đầu nhấn `SPACE` ngay lúc `playerTimer` vừa hết giờ (khi `shootPower < 3.6f`), lượt bị chuyển sang người khác nhưng cờ `isCharging` của người chơi đó vẫn đang là `true`. Đến vòng sau, ngay frame đầu tiên khi tới lượt mình, `handleInput` thấy `isCharging == true` mà không giữ `SPACE` nên gọi `releaseShot()` bắn luôn với lực cực nhẹ và mất lượt.
  - **Đã sửa:** Thêm hàm `resetCharge()` trong `Player` và gọi khi kết thúc lượt trong `GameWorld.update()` để reset `isCharging = false` và `shootPower = 0f`.

- [x] **3. Đạn bay nhanh xuyên qua địa hình mỏng hoặc nhân vật (Tunneling)** (`ProjectilePlayerHandler.java:L47-84`)
  - **Hiện trạng:** Mỗi frame, `checkCollision()` kiểm tra xem đạn có chạm đất hoặc chạm nhân vật không.
  - **Vấn đề:** Khi bắn full lực (`969`), đạn di chuyển ~16 pixel mỗi frame (ở 60 FPS) hoặc ~32 pixel nếu bị tụt FPS. `checkCollision()` chỉ kiểm tra đúng 1 điểm cuối `(bulletX, bulletY)` mà bỏ qua `projectile.getOldPos()`.
  - **Đã sửa:** Nội suy theo từng bước tối đa `2` pixel dọc đoạn thẳng từ `projectile.getOldPos()` đến `projectile.getPosition()`, cập nhật vị trí đạn về đúng điểm va chạm trước khi gọi `triggerExplosion()`.

- [x] **4. Khoảng cách nổ (AOE) tính từ góc dưới-trái của nhân vật thay vì tâm nhân vật** (`ProjectilePlayerHandler.java:L86-104`)
  - **Hiện trạng:** `triggerExplosion()` tính sát thương nổ lan dựa trên khoảng cách từ tâm vụ nổ đến `c.getPosition()`.
  - **Vấn đề:** `c.getPosition()` là góc dưới-trái của hitbox `69x69`. Nếu đạn trúng góc trên-phải của nhân vật (`+69, +69`), khoảng cách tới `c.getPosition()` là `97.5` pixel — gần như ở rìa bán kính nổ (`69 * 1.5 = 103.5`), khiến cú bắn trúng trực diện vào đầu/vai chỉ gây ~20 sát thương thay vì ~360 sát thương.
  - **Đã sửa:** Tính khoảng cách từ tâm của `c.getBounds()` (`c.getPosition().x + c.getBounds().width / 2f`, `c.getPosition().y + c.getBounds().height / 2f`) tới tâm vụ nổ.

- [x] **5. Kiểm tra mặt đất chỉ xét đúng 1 pixel ở mép trái và lỗi vận tốc trục Y khi leo dốc** (`Character.java:L99-141`, `Character.java:L240-279`)
  - **Hiện trạng:** `Character.update()` và `Character.move()` gọi `terrain.isSolid(position.x, position.y)` để kiểm tra đất và vách tường.
  - **Vấn đề:**
    1. Hitbox rộng `69` pixel từ `position.x` đến `position.x + bounds.width`, nhưng chỉ kiểm tra tại `position.x` (mép ngoài cùng bên trái). Đứng ở mép vực bên trái sẽ bị rơi dù 95% thân người vẫn ở trên đất.
    2. Trong `move()`, khi bị vách tường chặn (`canMove == false`), `velocity.x` không được gán về `0` và trạng thái vẫn chuyển sang `WALK` làm tốn Stamina. Khi leo dốc (`canMove == true`), gán `velocity.y = targetvY / dt` mà không reset `velocity.y` khi đứng trên đất làm nhân vật bị hất tung; vòng lặp đi xuống dốc cũng bị thoát ngay ở `drop = 0`. Ngoài ra khi rơi, `velocity.x -= 3.6 * dt` đẩy nhân vật trôi sang trái.
  - **Đã sửa:** Kiểm tra va chạm đất ở tâm đáy chân (`position.x + bounds.width / 2f`), hãm `velocity.x` về `0` đúng hướng khi rơi, cộng trực tiếp `position.y += targetvY` và sửa vòng lặp bám dốc xuống trong `move()`, reset `velocity.y = 0` khi chạm đất, và chuyển về `State.IDLE` khi bị tường chặn.

- [x] **6. Vị trí xuất hiện viên đạn dùng sai kích thước cố định và dễ tự nổ vào mặt người bắn** (`Player.java:L144-160`, `Projectile.java:L26-27, L132-138`, `ProjectilePlayerHandler.java:L77`)
  - **Hiện trạng:** `getBulletSpawnPosition()` tính tọa độ xuất phát của viên đạn khi bắn.
  - **Vấn đề:** Hàm dùng hằng số `PLAYER_WIDTH / 2f` (`32f`) thay vì kích thước thực tế `bounds.width / 2f` (`69 / 2f`). Ngoài ra, việc đẩy vị trí đạn ra xa `hitBoxRadius` (~48.8 pixel) khiến khi người chơi đứng sát vách đá/dốc nghiêng, viên đạn sinh ra nằm sâu bên trong lòng đất và nổ ngay lập tức vào mặt người bắn ở frame đầu tiên.
  - **Đã sửa:** Dùng `bounds.width / 2f` và `bounds.height / 2f`, sinh đạn gần tâm nhân vật hơn (`spawnOffset = 12f`), gắn `owner` cho `Projectile` và bỏ qua va chạm với chính người bắn trong `0.15s` đầu.

- [x] **7. Rò rỉ bộ nhớ (Memory Leak) của `FreeTypeFontGenerator` và `TextureAtlas` sau mỗi ván chơi** (`GameScreen.java:L86-91`, `GameWorld.java:L22-23, L55-63, L146-150`)
  - **Hiện trạng:** Khởi tạo `new FreeTypeFontGenerator(...)` trong `GameScreen` và `new TextureAtlas("Player_Texture/playerAtlas.atlas")` (`tess`) trong `GameWorld`.
  - **Vấn đề:** Không gọi `generator.dispose()` sau khi tạo font, không giải phóng `playerAtlas` trong `GameWorld.dispose()`, và `bigAtlas` bị `dispose()` 2 lần (ở cả `GameWorld` và `GameScreen`).
  - **Đã sửa:** Gọi `generator.dispose()` ngay sau `generateFont(parameter)`, lưu `playerAtlas` làm thuộc tính của `GameWorld` để giải phóng trong `GameWorld.dispose()`, và chỉ để chủ sở hữu giải phóng `bigAtlas` tránh double-dispose.

---

## Nên sửa (Should Fix)

- [ ] **8. Tốc độ xoay của viên đạn phụ thuộc vào FPS thay vì thời gian thực (`dt`)** (`Projectile.java:L108`)
  - **Vấn đề:** `spinRot += spinSpeed * velocity.len()` nằm trong hàm `render()` và không nhân với `dt`. Màn hình 144Hz sẽ làm đạn xoay nhanh gấp 2.4 lần màn hình 60Hz.
  - **Cách sửa:** Chuyển phép cộng góc xoay vào `Projectile.update(float dt, float gravity)` và nhân thêm `dt`.

- [x] **9. So sánh `Enum` qua `.toString() == "DEAD"` và chậm cập nhật số người sống sót** (`GameWorld.java:L90-124`)
  - **Vấn đề:** Dùng `==` để so sánh chuỗi trong Java, và chỉ kiểm tra trạng thái `DEAD` đối với người chơi đang trong lượt (`player`). Nếu người chơi B bị bắn chết trong lượt của người chơi A, `playerAliveLeft` và `pAlive` không giảm ngay mà phải đợi vòng lượt chạy tới xác của người chơi B mới cập nhật (và xác chết vẫn nhận lượt trong 1 frame).
  - **Đã sửa:** So sánh trực tiếp bằng `== Character.State.DEAD`, duyệt toàn bộ `playerList` mỗi frame để cập nhật `pAlive` và `playerAliveLeft` ngay lập tức (kèm kiểm tra `endGame()`), và bỏ qua người chơi đã chết khi chuyển `currentPlayerIndex`.

- [ ] **10. Đường dẫn file ảnh dùng dấu gạch chéo ngược `\` của Windows** (`MainMenuScreen.java:L34`)
  - **Vấn đề:** `"Game_Texture\\demomenu_removebg.png"` chạy được khi mở thư mục trên Windows nhưng sẽ crash (`GdxRuntimeException: Couldn't load file`) khi đóng gói ra file `.jar` hoặc chạy trên macOS/Linux.
  - **Cách sửa:** Đổi thành `"Game_Texture/demomenu_removebg.png"`.

- [ ] **11. Camera bị lệch/kẹt khi cửa sổ game lớn hơn kích thước bản đồ** (`GameWorld.java:L91-92`)
  - **Vấn đề:** `MathUtils.clamp(camera.x, screenW / 2f, mapW - screenW / 2f)` sẽ bị đảo ngược (`min > max`) nếu người chơi phóng to cửa sổ trên màn hình độ phân giải cao lớn hơn kích thước ảnh map.
  - **Cách sửa:** Chỉ `clamp` khi `terrain.getMapWidth() > viewport.getScreenWidth()`, ngược lại đặt camera ở chính giữa bản đồ (`terrain.getMapWidth() / 2f`). Tương tự cho trục Y.

- [ ] **12. Chưa có Unit Test tự động cho logic vật lý, sát thương và vòng lượt** (`core/src/test`)
  - **Vấn đề:** Toàn bộ công thức tính khoảng cách nổ AOE, phá hủy mảng bitmask của địa hình và chuyển lượt chưa có test tự động.
  - **Cách sửa:** Thêm JUnit test trong `core/src/test/java` để kiểm tra công thức sát thương nổ, đường đạn và logic chuyển lượt.

- [ ] **13. Code thừa và hàm trùng lặp không được sử dụng** (`ProjectilePlayerHandler.java:L25-41`, `Character.java:L336-362`, `Player.java:L167-169`, `Terrain.java:L51-55`)
  - **Vấn đề:**
    - `ProjectilePlayerHandler.fire()` bị trùng với `Player.shoot()`, không nơi nào gọi, và dùng sai góc bắn (`getShootAngle()` thay vì `getActualShootAngle()`).
    - `Character.confirmPosition()`, `Character.setGrounded()`, `Player.isReadyToShoot()`, `Player.setLastShotPower()`, `Terrain.render(batch, w, h)` không được sử dụng.
  - **Cách sửa:** Xóa các hàm thừa để tránh gọi nhầm khi phát triển tiếp (~65 dòng code).

- [ ] **14. Khai báo 6 thư viện lớn trong Gradle nhưng không sử dụng** (`core/build.gradle:L5-13`, `lwjgl3/build.gradle:L32-36`)
  - **Vấn đề:** Dự án đang kéo `ashley`, `gdx-ai`, `gdx-box2d`, `box2dlights`, `gdx-bullet` (3D physics), và `gdx-controllers` vào bản build nhưng tự viết hệ thống vật lý 2D riêng và không dùng bất kỳ class nào từ 6 thư viện này.
  - **Cách sửa:** Xóa các dependency không dùng khỏi `core/build.gradle` và `lwjgl3/build.gradle` (chỉ giữ lại `gdx` và `gdx-freetype`), giúp giảm ~25 MB dung lượng file JAR.

---

## Tối ưu nhỏ (Nice to Have)

- [ ] **15. Gọi lặp hàm `pixmap.setBlending()` trong vòng lặp pixel và căn chỉnh UI mỗi frame** (`Terrain.java:L93-104`, `GameScreen.java:L138`)
  - **Vấn đề:** `Terrain.destroyTerrain()` gọi `pixmap.setBlending(Pixmap.Blending.None)` ở mỗi pixel bên trong 2 vòng lặp `for` lồng nhau (tối đa ~15.000 lần mỗi vụ nổ). Ngoài ra `GameScreen.render()` gọi `endGame.alignCenter(...)` ở mọi frame dù ván đấu chưa kết thúc.
  - **Cách sửa:** Đưa `pixmap.setBlending(Pixmap.Blending.None)` ra ngoài vòng lặp `for` trong `Terrain.java`, và chuyển `endGame.alignCenter(...)` vào hàm `GameScreen.resize()`.
