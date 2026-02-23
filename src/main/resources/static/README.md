# 静的リソース - CSS & JavaScript

このディレクトリには、図書館蔵書管理システムのフロントエンド機能を強化するためのカスタムCSS、JavaScript、およびその他の静的リソースが含まれています。

## ディレクトリ構造

```
static/
├── css/
│   └── style.css          # カスタムスタイルシート
├── js/
│   ├── main.js            # メインJavaScript機能
│   ├── validation.js      # フォームバリデーション強化
│   └── ui-enhancements.js # UI機能強化
└── README.md              # このファイル
```

## CSS機能 (style.css)

### 主な機能

1. **レスポンシブデザイン**
   - モバイル、タブレット、デスクトップに対応
   - Bootstrap 5と統合
   - メディアクエリによる最適化

2. **カスタムコンポーネント**
   - 統計カード（アニメーション付き）
   - ステータスバッジ（色分け）
   - 検索フォーム（背景色付き）
   - 詳細表示グリッド

3. **視覚的フィードバック**
   - ホバーエフェクト
   - トランジション効果
   - パルスアニメーション（延滞表示）
   - フェードイン/スライドインアニメーション

4. **アクセシビリティ**
   - フォーカス表示の強化
   - スクリーンリーダー対応
   - 高コントラスト表示

5. **印刷スタイル**
   - 印刷時の最適化
   - 不要な要素の非表示

### ステータスクラス

- `.status-available` - 利用可能（緑）
- `.status-loaned` - 貸出中（黄）
- `.status-decommissioned` - 除籍（灰）
- `.status-active` - 有効（緑）
- `.status-inactive` - 無効（灰）
- `.status-overdue` - 延滞（赤、パルスアニメーション）

### カスタムクラス

- `.search-form` - 検索フォームコンテナ
- `.stat-card` - 統計カード
- `.detail-grid` - 詳細表示グリッド
- `.empty-state` - 空状態表示
- `.action-buttons` - アクションボタングループ
- `.info-card` - 情報カード（左ボーダー付き）

## JavaScript機能

### main.js - コア機能

1. **自動アラート非表示**
   - 成功メッセージを5秒後に自動非表示

2. **確認ダイアログ**
   - 削除/除籍操作の確認
   - `data-confirm`属性を使用

3. **フォームバリデーション**
   - HTML5バリデーションの強化
   - `.needs-validation`クラスを使用

4. **テーブル行クリック**
   - `data-href`属性で行全体をクリック可能に

5. **ツールチップ/ポップオーバー**
   - Bootstrap 5コンポーネントの初期化

6. **ユーティリティ関数**
   - `showLoading()` - ローディングスピナー表示
   - `hideLoading()` - ローディングスピナー非表示
   - `formatDate()` - 日付フォーマット

### validation.js - バリデーション強化

1. **カスタムバリデーションルール**
   - ISBN検証（ISBN-10/ISBN-13）
   - 出版年検証（1000年〜来年）
   - 連絡先検証（メール/電話）
   - 名前検証（特殊文字チェック）

2. **リアルタイムバリデーション**
   - フィールドのblurイベントで検証
   - エラーメッセージの即時表示

3. **文字数カウンター**
   - maxlength属性のある入力フィールドに自動追加
   - 90%到達時に警告色表示

4. **未保存変更の警告**
   - ページ離脱時の確認ダイアログ

5. **ISBN自動フォーマット**
   - ハイフン自動挿入

6. **二重送信防止**
   - 送信ボタンの無効化
   - ローディング表示

### ui-enhancements.js - UI機能強化

1. **トップへ戻るボタン**
   - スクロール時に表示
   - スムーズスクロール

2. **テーブル行ハイライト**
   - マウスオーバー時の強調表示

3. **統計カウンターアニメーション**
   - 数値のカウントアップアニメーション

4. **フィルターチップ**
   - 検索条件の視覚的表示
   - ワンクリックでクリア可能

5. **折りたたみセクション**
   - `data-collapsible`属性で有効化

6. **クイック検索**
   - 検索候補の表示（準備済み）

7. **印刷機能**
   - `data-print`属性で有効化

8. **エクスポート機能**
   - テーブルをCSVにエクスポート
   - `data-export="csv"`属性で有効化

9. **ダークモード切り替え**
   - `data-dark-mode-toggle`属性で有効化
   - LocalStorageに設定保存

10. **遅延読み込み**
    - 画像の遅延読み込み
    - `data-src`属性を使用

## 使用方法

### 基本的な使用

すべてのJavaScriptファイルは`layout.html`で自動的に読み込まれます。特別な設定は不要です。

### カスタムバリデーション

```html
<!-- ISBN入力フィールド -->
<input type="text" name="isbn" class="form-control" placeholder="ISBN番号">

<!-- 出版年入力フィールド -->
<input type="number" name="publishYear" class="form-control" min="1000" max="9999">

<!-- 連絡先入力フィールド -->
<input type="text" name="contact" class="form-control" placeholder="メールまたは電話番号">
```

### 確認ダイアログ

```html
<button data-confirm="本当に削除しますか？" class="btn btn-danger">削除</button>
```

### クリック可能なテーブル行

```html
<tr data-href="/books/123">
    <td>書籍タイトル</td>
    <td>著者名</td>
</tr>
```

### 自動送信セレクト

```html
<select class="form-select auto-submit" name="status">
    <option value="">すべて</option>
    <option value="AVAILABLE">利用可能</option>
</select>
```

### エクスポートボタン

```html
<button data-export="csv" class="btn btn-secondary">
    <i class="bi bi-download"></i> CSVエクスポート
</button>
```

### 印刷ボタン

```html
<button data-print class="btn btn-secondary">
    <i class="bi bi-printer"></i> 印刷
</button>
```

### 折りたたみセクション

```html
<div class="card" data-collapsible>
    <div class="card-header">セクションタイトル</div>
    <div class="card-body">
        <!-- コンテンツ -->
    </div>
</div>
```

### 自動保存フォーム

```html
<form data-autosave="book-form">
    <!-- フォームフィールド -->
</form>
```

## キーボードショートカット

- `Ctrl/Cmd + K` - 検索フィールドにフォーカス
- `Escape` - モーダルを閉じる

## ブラウザ対応

- Chrome 90+
- Firefox 88+
- Safari 14+
- Edge 90+

## パフォーマンス最適化

1. **CSS**
   - トランジション効果の最適化
   - 不要なセレクタの削減
   - メディアクエリの効率化

2. **JavaScript**
   - イベントリスナーの効率的な使用
   - デバウンス処理（検索入力）
   - Intersection Observer（遅延読み込み）

## カスタマイズ

### 色の変更

`style.css`の先頭で色変数を定義して使用することを推奨：

```css
:root {
    --primary-color: #0d6efd;
    --success-color: #198754;
    --warning-color: #ffc107;
    --danger-color: #dc3545;
}
```

### アニメーション速度の調整

```css
* {
    transition-duration: 0.2s; /* この値を変更 */
}
```

## トラブルシューティング

### JavaScriptが動作しない

1. ブラウザのコンソールでエラーを確認
2. Bootstrap 5が正しく読み込まれているか確認
3. スクリプトの読み込み順序を確認

### スタイルが適用されない

1. ブラウザのキャッシュをクリア
2. CSSファイルのパスを確認
3. Bootstrap 5のスタイルと競合していないか確認

### バリデーションが機能しない

1. フォームに`needs-validation`クラスが付いているか確認
2. 入力フィールドに適切な`name`属性があるか確認
3. ブラウザのHTML5バリデーションが有効か確認

## 今後の拡張

- [ ] AJAX検索機能
- [ ] リアルタイム通知
- [ ] チャート/グラフ表示
- [ ] ドラッグ&ドロップファイルアップロード
- [ ] オフライン対応（Service Worker）
- [ ] 多言語対応

## ライセンス

このプロジェクトの一部として、同じライセンスの下で提供されます。
