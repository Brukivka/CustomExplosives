# CustomExplosives
## Українська версія
## 📖 про плагін
Плагін для **Paper**, який був спеціальний під мій сервер який я перестав підтримувати.
простий розважальний плагін який додає **20 видів ТНТ** і **3 інструменти**.
для цього плагіна _я не планую робити обнови_ я виклав вихідний код і .jar для того щоб цей плагін просто не стояв десь глибоко в папках і щоб комусь це згодилось.
плагін створювався на версії **1.20.4** і тестувався на сервері **1.21.4**. на данний момент плагін використовує paperAPI 1.20.4, але я тестував на найновішій на данний момент збірці Paper **(1.21.11-127-main@bd74bf6)** і він вроді добре працює.
цей плагін _не є написаний професійно_ і я розумію що можна було багато оптимізовувати, якби я розробляв сервер я би можливо ще його оптимізував але я зупинив цей проєкт і як я вище говорив вирішив його викласти.
і ще цікаві факти, перед викладанням я ще підправив плагін колись він називався **CustomTNTVault**, назва пішла від того що цей плагін додав кастомні ТНТ і **Vault** від плагіна Vault тому що плагін мав мати економіку (наприклад при вибуху ТНТ давати гроші) але я цю ідею не реалізував тому щоб не було проблем я прибрав з плагіна залежність Vault, і це ще для того щоб не було проблеми з ліцензією (я не мав часу рішати яка там ліцензія тому просто прибрав те що не потрібно щоб не було проблем). плагін був переназваний в **TNTPlus** тому що плагін **CustomTNT** вже існує, потім виявилось що **TNTPlus** існує тому назвав **CustomExplosives**

## особливості
- 20 видів кастомних ТНТ
- 3 предмети
- захист від підробки ковадлом
- сумісність
- простота
- дуже потужні ТНТ і вибухи
- екстремальні ефекти

## Види ТНТ
1. **ArrowTNT** - випускає стріли в випадкових напрямках раз в тік 10 разів по 11 стріл.
2. **BlackHoleTNT** - найпотужніше ТНТ в плагіні. Коли ТНТ вибухає, всі гравці на сервері переходять в Spectator і телепортуються над самим ТНТ після катсцени гравці повертаються в попередній режим гри й на попередні координати, засмоктує блоки, затягує всі сутності в радіусі ~80 блоків (крім гравців в Spectator), створюється куля радіусом ~22 з ТНТ потужністю 7.0F, і створюється величезний кратер приблизо 90 блоків діаметром, 75% блоків стають обсидіаном, базальтом, глибокосланцевим кругляком, блоком вугілля і чорним бетоном (обвуглення кратера), в радіусі 200Х200Х30блоків з шансом 60% з'являється вогонь, у радіусі 500 блоків всім сутностям надається 1000Damage... ⚠ попередження: _це ТНТ дуже потужне і спокійно може гальмувати потужні сервери, на слабих серверах може викликати виліт сервера_.
3. **CascadeTNT** - коли вибухає ТНТ у випадкових напрямках вилітають 10 ТНТ і з цих 10 ТНТ вилітає ще 10 ТНТ, далі цикл закінчується.
4. **CobaltNuclearTNT** - потужне ТНТ, створює 5 вибухів потужністю 15.0F, створює 300 ТНТ з випадковими позиціями з таймером 10-30 тіків (1-1.5С), у радіусі 100 блоків випадковий вогонь з шансом 25%, у радіусі 150 блоків гравці отримують ефекти: отруєння 30 секунд, висушення 15 секунд, ефект "світіння" 30 секунд. ⚠ попередження: _це ТНТ дуже неоптимізоване і потужне, воно може легко знизити TPS навіть на потужних серверах_.
5. **FireballStormTNT** - випускає в випадкові напрямки 150 фаєрболів.
6. **HealingTNT** - дає ефект регенерації, але при вибуху всерівно дає шкоди, насправді досить криво працює.
7. **ImpactTNT** - його можна кидати з руки й при дотику він вибухає (по факту при 0.3 блоки в секунду або дотику до сутності).
8. **LaunchTNT** - підкидає всі сутності у радіусі 30 блоків у верх.
9. **LavaTNT** - створює лаву.
10. **LightningTNT** - створює блискавку, кратер і якщо близько бути, то даються ефекти сліпоти й нудоти + відкидання.
11. **NatureTNT** - це ТНТ не ламає блоки вибухом, створює дерева блоки трави й саджанці дуба.
12. **NuclearTNT** - потужне ТНТ, після вибуху створюється сфера радіусом 30 блоків з повітря, створює 500 блоків вогню по колу, на гравців в радіусі 75 блоків накладаються ефекти: висушення 20 секунд, повільність 25 секунд, Confusion 20 секунд, сліпота 5 секунд).
13. **RainTNT** - після вибуху протягом всього часу створює 50 ТНТ кожні 4 тіки над ТНТ на висоті 20-30 блоків.
14. **ShockwaveTNT** - Круте ТНТ! після вибуху створює 8 хвиль які розширюються, кожні 10 тіків нова хвиля, хвилі відкидають гравців.
15. **SkyLineTNT** - після вибуху з самого верху (320 блоків по Y) кожен тік зменшується на Y на 1 доходить до -60 по Y і на кожному рівні висоти з'являється ТНТ. досить потужний.
16. **StarlightTNT** - після вибуху створює вибух без шкоди (в теорії, але на практиці є шкода) вилітає 6 феєрверків у верх з випадковим кольором, ефектом і подібним і дає багато красивих частинок.
17. **ThrowableTNT** - ТНТ яке можна кидати з руки.
18. **TNTX** - посилений і покращений варіант простого ТНТ. після вибуху створює вибух силою 8.0F, підпалює територію (незначно) + додаткові ефекти.
19. **VoidTNT** - після вибуху створюється ефект порталу в який засмоктуються сутності у радіусі 8 блоків і після цього вибухає зі силою 8F. додатково знищує блоки 7Х7Х7.
20. **WaterTNT** - створює куб води.

## види предметів
1. **Triple Pickaxe** (або кайло 3Х3Х3) - досить крутий інструмент, ламає всі блоки одного типу (того який був зламаний) в радіусі 3Х3Х3блоки, має захист від ламання незламних блоків (бедрок, бар'єр і інші системні), сумісний з іншими плагінами тим самим з WorldGuard або іншими плагінами які взаємодіють з блоками (наприклад плагіни на скіли) і випадає лут, захист від рекурсії, має зачарування ефективність 255, незламність 255, ремонт 255, і удача 5. практично незламне, але _може робити навантаження на сервер особливо коли багато гравців_.
2. **Wide Shovel** (або лопата 6Х1Х6) - копає типові для лопати земляні блоки в площині 7Х7 залежну від напрямку гравця, наприклад воно може копати стіни або вертикально блоки, так само має зачарування ефективність 255, незламність 255, ремонт 255, і удача 5, захист від рекурсії й подібне і так само може робити навантаження.
3. **ExplosionResistantChestplate** (або противибуховий нагрудник) - дає захист від вибухів. значення захисту від вибухів може бути від 0 до 1, 0 - це немає захисту, 1 - це повний імунітет до вибухів, а, наприклад 0.5 - це 50% заблокованої шкоди від вибуху. нагрудник незламний і має додаткове зачарування Захист від вибухів 10.

## команди
є дві основні команди.
1. **/givecustomtnt <гравець> <тип> [кількість]**. існує 20 видів тнт (як описано вище) і є Tabcomplete тобто вручну можна не писати назви, так само для кількості є TabComplete 1, 8, 16, 32, 64. якщо в кількості нічого не написати буде видано 1 предмет. працює тільки для гравців з правами Operator або консоль.
2. **/givecustomitem <гравець> <тип> [кількість]**. аналогічна команда для предметів.

## залежності
- Java 17 або вище
- сервер Paper

## встановлення
1. завантажте .jar файл.
2. перемістіть його в теку /plugins сервера.
3. перезапустіть сервер.

## 🔧 як зібрати

### вимоги
- Maven
- Java 17+

### Збірка через термінал
mvn clean package

Після успішної збірки .jar файл буде у теці: target/

### Збірка за допомогою IntelliJ IDEA
Якщо ви використовуєте IntelliJ IDEA Community Edition:
1. відкрийте панель Maven (праворуч)
2. натисніть на Lifecycle
3. натисніть Package
Скомпільований .jar з'явиться в теці Target/

## ⚠ Застереження

Цей плагін містить надзвичайно сильні ефекти (особливо **BlackHoleTNT**, **CobaltNuclearTNT**).
Він може спричинити затримку сервера або тимчасове зависання.

Він НЕ оптимізований для робочих серверів.
Використовуйте лише на тестових/розважальних серверах.

Цей плагін надається «_як є_».
Автор не несе відповідальності за збої сервера, втрату даних або проблеми з продуктивністю.
Використовуйте на свій страх і ризик.

## 📌 Статус проєкта
Цей проєкт більше **не підтримується**. 
Оновлення, виправлення помилок чи підтримка не надаватимуться.

## ліцензія
Цей проєкт ліцензовано за **ліцензією MIT**.


## English Version
## 📖 About the plugin
A plugin for **Paper** that was made specifically for my server, which I have stopped maintaining.
A simple fun plugin that adds **20 types of TNT** and **3 tools**.
For this plugin, _I do not plan to make updates_. I released the source code and the .jar so that this plugin would not just sit somewhere deep in folders and so that it might be useful to someone.
The plugin was created for version 1.20.4 and tested on server version 1.21.4. Currently, the plugin uses paperAPI 1.20.4, but I tested it on the latest available Paper build at the time (1.21.11-127-main@bd74bf6) and it seems to work well.
This plugin is not written professionally, and I understand that it could have been optimized much more. If I were developing a server, I might have optimized it further, but I stopped this project and, as mentioned above, decided to publish it.
Some interesting facts: before publishing, I modified the plugin. It was previously called **CustomTNTVault**. The name came from the fact that the plugin added custom TNT and **Vault** from the Vault plugin because it was supposed to have an economy (for example, giving money on TNT explosion), but I did not implement this idea. Therefore, to avoid issues, I removed the Vault dependency from the plugin. This was also done to avoid license problems (I did not have time to decide which license to use, so I simply removed unnecessary parts to avoid issues).
The plugin was renamed to **TNTPlus** because **CustomTNT** already existed. Later it turned out that **TNTPlus** also existed, so it was finally named **CustomExplosives**.

## Features
- 20 types of custom TNT
- 3 items
- Anvil duplication protection
- Compatibility
- Simplicity
- Very powerful TNT and explosions
- Extreme effects

## TNT Types
1. **ArrowTNT** - shoots arrows in random directions once per tick, 10 times with 11 arrows each time.
2. **BlackHoleTNT** - the most powerful TNT in the plugin. When it explodes, all players on the server switch to Spectator mode and are teleported above the TNT. After the cutscene, players return to their previous game mode and previous coordinates. It sucks in blocks and pulls all entities within ~80 blocks (except Spectator players). A sphere with radius ~22 is created with explosion power 7.0F, and a huge crater of approximately 90 blocks in diameter is generated. 75% of blocks become obsidian, basalt, deepslate cobblestone, coal block, and black concrete (crater scorching). Within a 200x200x30 block area, there is a 60% chance of fire. Within 500 blocks, all entities receive 1000 damage... ⚠ warning: _this TNT is extremely powerful and can easily lag powerful servers; on weak servers it may cause a server crash_.
3. **CascadeTNT** - when it explodes, 10 TNT are launched in random directions, and from those 10 TNT another 10 TNT are launched. Then the cycle ends.
4. **CobaltNuclearTNT** - powerful TNT, creates 5 explosions with power 15.0F, spawns 300 TNT at random positions with a timer of 10–30 ticks (1–1.5s). Within 100 blocks there is random fire with a 25% chance. Within 150 blocks players receive effects: poison for 30 seconds, wither for 15 seconds, and glowing for 30 seconds. ⚠ warning: _this TNT is very unoptimized and powerful; it can easily reduce TPS even on powerful servers_.
5. **FireballStormTNT** - shoots 150 fireballs in random directions
6. **HealingTNT** - gives regeneration effect, but still deals damage on explosion; actually works quite poorly.
7. **ImpactTNT** - can be thrown from hand and explodes on contact (at 0.3 blocks per second or contact with an entity).
8. **LaunchTNT** - launches all entities within a 30-block radius upward.
9. **LavaTNT** - creates lava.
10. **LightningTNT** - creates lightning, a crater, and if nearby, gives blindness and nausea effects + knockback.
11. **NatureTNT** - does not break blocks with explosion; creates trees, grass blocks, and oak saplings.
12. **NuclearTNT** - powerful TNT; after explosion, a sphere with radius 30 blocks of air is created; creates 500 fire blocks in a circle. Players within 75 blocks receive effects: wither for 20 seconds, slowness for 25 seconds, confusion for 20 seconds, blindness for 5 seconds.
13. **RainTNT** - after explosion, continuously creates 50 TNT every 4 ticks above the TNT at height 20–30 blocks.
14. **ShockwaveTNT** - Cool TNT! After explosion, creates 8 expanding waves; every 10 ticks a new wave appears; waves knock back players.
15. **SkyLineTNT** - after explosion from the top (320 blocks on Y), Y decreases by 1 each tick until -60 Y, and at each level TNT appears. Quite powerful.
16. **StarlightTNT** - creates an explosion without damage (theoretically, but in practice there is damage). Launches 6 fireworks upward with random colors and effects and creates many beautiful particles.
17. **ThrowableTNT** - TNT that can be thrown from hand.
18. **TNTX** - enhanced and improved version of basic TNT. Creates an explosion with power 8.0F, slightly ignites the area + additional effects.
19. **VoidTNT** - after explosion, a portal effect is created that sucks in entities within 8 blocks and then explodes with power 8F. Additionally destroys blocks in a 7x7x7 area.
20. **WaterTNT** - creates a water cube.

## Item Types
1. **Triple Pickaxe** (3x3x3 pickaxe) - breaks all blocks of the same type within a 3x3x3 radius. Has protection from breaking unbreakable blocks (bedrock, barrier, system blocks). Compatible with other plugins such as WorldGuard or block-interaction plugins. Drops loot, has recursion protection. Enchantments: Efficiency 255, Unbreaking 255, Mending 255, Fortune 5. Practically unbreakable, **but may cause server load, especially with many players**.
2. **Wide Shovel** (6x1x6 shovel) - digs typical shovel blocks in a 7x7 plane depending on player direction. Can dig walls or vertical blocks. Also has Efficiency 255, Unbreaking 255, Mending 255, Fortune 5, recursion protection, _and may cause load_.
3. **ExplosionResistantChestplate** (explosion-resistant chestplate) - provides explosion protection. Protection value can be from 0 to 1. 0 - no protection, 1 - full immunity, 0.5 - 50% damage blocked. The chestplate is unbreakable and has additional Explosion Protection 10 enchantment.

## Commands
There are two main commands:
**/givecustomtnt <player> <type> [amount]**. There are 20 TNT types (as described above). Supports TabComplete. For amount: 1, 8, 16, 32, 64. If no amount is specified, 1 item is given. Works only for Operators or console.
**/givecustomitem <player> <type> [amount]**. Similar command for items.

## Dependencies
- Java 17 or higher
- Paper server

## Installation
1. Download the .jar file.
2. Move it to the server /plugins folder.
3. Restart the server.

## 🔧 How to Build
### Requirements
- Maven
- Java 17+

### Build via terminal
mvn clean package

After successful build, the .jar file will be located in the target/ folder.

### Build using IntelliJ IDEA
If you use IntelliJ IDEA Community Edition:
1. Open the Maven panel (on the right).
2. Click on Lifecycle.
3. Click Package.
The compiled .jar will appear in the Target/ folder.

## ⚠ Warning

This plugin contains extremely powerful effects (especially BlackHoleTNT, CobaltNuclearTNT).
It may cause server lag or temporary freezing.

It is NOT optimized for production servers.
Use only on test/fun servers.

This plugin is provided "as is".
The author is not responsible for server crashes, data loss, or performance issues.
Use at your own risk.

## 📌 Project Status
This project is no longer maintained.
No updates, bug fixes, or support will be provided.

## License
This project is licensed under the MIT License.