#!/bin/bash
# ============================================================
# 合作社农产品仓储管理系统 - 冒烟测试脚本
# 日期: 2026-09-21
# ============================================================

BASE="http://localhost:8080/api"
PASS=0
FAIL=0
TOTAL=0

# 测试结果记录
echo "=========================================="
echo "  合作社农产品仓储管理系统 - 冒烟测试报告"
echo "  测试时间: $(date '+%Y-%m-%d %H:%M:%S')"
echo "=========================================="
echo ""

# 辅助函数：测试 API
test_api() {
    local desc="$1"
    local method="$2"
    local url="$3"
    local data="$4"
    local expect_code="$5"

    TOTAL=$((TOTAL + 1))

    if [ "$method" = "GET" ]; then
        RESP=$(curl -s -w "\n%{http_code}" "$BASE$url" 2>&1)
    elif [ "$method" = "POST" ]; then
        RESP=$(curl -s -w "\n%{http_code}" -X POST -H "Content-Type: application/json" -d "$data" "$BASE$url" 2>&1)
    elif [ "$method" = "PUT" ]; then
        RESP=$(curl -s -w "\n%{http_code}" -X PUT -H "Content-Type: application/json" -d "$data" "$BASE$url" 2>&1)
    elif [ "$method" = "DELETE" ]; then
        RESP=$(curl -s -w "\n%{http_code}" -X DELETE "$BASE$url" 2>&1)
    fi

    HTTP_CODE=$(echo "$RESP" | tail -1)
    BODY=$(echo "$RESP" | sed '$d')

    # 提取 code 字段
    API_CODE=$(echo "$BODY" | grep -o '"code":[0-9]*' | head -1 | cut -d: -f2)

    if [ "$API_CODE" = "$expect_code" ] || [ "$HTTP_CODE" = "$expect_code" ]; then
        echo "✅ PASS | $desc"
        echo "   响应: $BODY" | head -c 200
        echo ""
        PASS=$((PASS + 1))
    else
        echo "❌ FAIL | $desc"
        echo "   期望code: $expect_code, 实际HTTP: $HTTP_CODE, API: $API_CODE"
        echo "   响应: $BODY" | head -c 300
        echo ""
        FAIL=$((FAIL + 1))
    fi
    echo "---"
}

# ============================================================
# 模块一：成员管理 (Member)
# ============================================================
echo "📦 模块一：成员管理 (Member)"
echo ""

test_api "查询所有成员" "GET" "/member/findAll" "" "200"
test_api "按ID查询成员" "GET" "/member/findById/1" "" "200"

# 测试密码是否泄露
echo ""
echo "🔒 安全测试：检查密码是否从 API 响应中隐藏"
MEMBER_RESP=$(curl -s "$BASE/member/findAll")
if echo "$MEMBER_RESP" | grep -q '"password"'; then
    echo "❌ FAIL | 密码字段仍在 API 响应中泄露！"
    FAIL=$((FAIL + 1))
else
    echo "✅ PASS | 密码字段已成功隐藏（@JsonIgnore 生效）"
    PASS=$((PASS + 1))
fi
TOTAL=$((TOTAL + 1))
echo "---"

# 新增成员
echo ""
echo "📝 测试新增成员"
test_api "新增成员-正常" "POST" "/member/insert" '{"name":"测试成员","phone":"13900001111","username":"testuser","password":"test123456","role":"MEMBER"}' "200"

# 查询刚新增的成员（获取ID）
NEW_MEMBER_ID=$(curl -s "$BASE/member/findAll" | grep -o '"id":[0-9]*' | head -1 | cut -d: -f2)
echo "   新增成员ID: $NEW_MEMBER_ID"

# 编辑成员（不传密码，验证密码不被清空）
echo ""
echo "📝 测试编辑成员（不传密码）"
test_api "编辑成员-不传密码" "PUT" "/member/update" "{\"id\":$NEW_MEMBER_ID,\"name\":\"测试成员改名\",\"phone\":\"13900002222\",\"username\":\"testuser\",\"role\":\"MEMBER\"}" "200"

# 验证密码仍然存在
echo ""
echo "🔒 安全测试：编辑后密码是否仍存在"
MEMBER_DETAIL=$(curl -s "$BASE/member/findById/$NEW_MEMBER_ID")
echo "   成员详情: $MEMBER_DETAIL" | head -c 200
echo ""
echo "   (密码字段不应出现在响应中，但数据库中应仍保留)"
echo "---"

# 删除成员
echo ""
echo "🗑️ 测试删除成员"
test_api "删除测试成员" "DELETE" "/member/delete/$NEW_MEMBER_ID" "" "200"

# 校验测试
echo ""
echo "⚠️ 参数校验测试"
test_api "新增成员-姓名为空" "POST" "/member/insert" '{"name":"","phone":"13900001111","username":"testuser2","password":"test123456","role":"MEMBER"}' "400"
test_api "新增成员-缺少必填" "POST" "/member/insert" '{"phone":"13900001111"}' "400"

echo ""
echo "================================================"
echo ""

# ============================================================
# 模块二：农产品管理 (Product)
# ============================================================
echo "📦 模块二：农产品管理 (Product)"
echo ""

test_api "查询所有农产品" "GET" "/product/findAll" "" "200"
test_api "按ID查询农产品" "GET" "/product/findById/1" "" "200"
test_api "新增农产品" "POST" "/product/insert" '{"name":"测试产品","category":"蔬菜","origin":"测试产地","unit":"公斤","certification":"有机","shelfLifeDays":7}' "200"

# 获取新增产品ID
NEW_PRODUCT_ID=$(curl -s "$BASE/product/findAll" | grep -o '"id":[0-9]*' | head -1 | cut -d: -f2)
echo "   新增产品ID: $NEW_PRODUCT_ID"

test_api "编辑农产品" "PUT" "/product/update" "{\"id\":$NEW_PRODUCT_ID,\"name\":\"测试产品改名\",\"category\":\"水果\",\"origin\":\"改名产地\",\"unit\":\"公斤\",\"certification\":\"绿色\",\"shelfLifeDays\":14}" "200"
test_api "删除农产品" "DELETE" "/product/delete/$NEW_PRODUCT_ID" "" "200"

echo ""
echo "================================================"
echo ""

# ============================================================
# 模块三：客户管理 (Customer)
# ============================================================
echo "📦 模块三：客户管理 (Customer)"
echo ""

test_api "查询所有客户" "GET" "/customer/findAll" "" "200"
test_api "按ID查询客户" "GET" "/customer/findById/1" "" "200"
test_api "新增客户" "POST" "/customer/insert" '{"name":"测试客户","type":"批发商","contact":"测试人","phone":"13800001111","address":"测试地址","creditLevel":"A"}' "200"

NEW_CUSTOMER_ID=$(curl -s "$BASE/customer/findAll" | grep -o '"id":[0-9]*' | head -1 | cut -d: -f2)
echo "   新增客户ID: $NEW_CUSTOMER_ID"

test_api "编辑客户" "PUT" "/customer/update" "{\"id\":$NEW_CUSTOMER_ID,\"name\":\"测试客户改名\",\"type\":\"商超\",\"contact\":\"改名人\",\"phone\":\"13800002222\",\"address\":\"改名地址\",\"creditLevel\":\"B\"}" "200"
test_api "删除客户" "DELETE" "/customer/delete/$NEW_CUSTOMER_ID" "" "200"

echo ""
echo "================================================"
echo ""

# ============================================================
# 模块四：库存管理 (Inventory)
# ============================================================
echo "📦 模块四：库存管理 (Inventory)"
echo ""

test_api "查询所有库存" "GET" "/inventory/findAll" "" "200"
test_api "按ID查询库存" "GET" "/inventory/findById/1" "" "200"
test_api "手动新增库存" "POST" "/inventory/insert" '{"productId":1,"batchNo":"B20260921001","quantity":100,"location":"A区-01号库","status":"正常"}' "200"

INVENTORY_ID=$(curl -s "$BASE/inventory/findAll" | grep -o '"id":[0-9]*' | head -1 | cut -d: -f2)
echo "   新增库存ID: $INVENTORY_ID"

test_api "编辑库存" "PUT" "/inventory/update" "{\"id\":$INVENTORY_ID,\"productId\":1,\"batchNo\":\"B20260921001\",\"quantity\":200,\"location\":\"A区-02号库\",\"status\":\"正常\"}" "200"

echo ""
echo "================================================"
echo ""

# ============================================================
# 模块五：出入库单据 (WarehouseOrder) - 核心业务流程
# ============================================================
echo "📦 模块五：出入库单据 (WarehouseOrder) - 核心业务"
echo ""

test_api "查询所有单据" "GET" "/order/findAll" "" "200"

# 入库流程
echo ""
echo "📥 入库单完整流程测试"
test_api "创建入库单" "POST" "/order/insert" '{"type":"IN","productId":1,"memberId":1,"quantity":50,"unitPrice":10,"location":"A区-01号库","remark":"冒烟测试入库"}' "200"

# 获取刚创建的入库单ID
IN_ORDER_ID=$(curl -s "$BASE/order/findAll" | python3 -c "import sys,json; data=json.load(sys.stdin)['data']; orders=[o for o in data if o.get('remark')=='冒烟测试入库']; print(orders[0]['id'] if orders else '')" 2>/dev/null)
echo "   入库单ID: $IN_ORDER_ID"

if [ -n "$IN_ORDER_ID" ]; then
    test_api "审核入库单" "PUT" "/order/approve/$IN_ORDER_ID" "" "200"
    test_api "完成入库单（触发stockIn）" "PUT" "/order/complete/$IN_ORDER_ID" "" "200"
fi

# 出库流程
echo ""
echo "📤 出库单完整流程测试"
# 先查询可用批次
echo "   查询可用库存批次..."
INVENTORY_DATA=$(curl -s "$BASE/inventory/findAll")
echo "   库存数据: $INVENTORY_DATA" | head -c 300
echo ""

test_api "创建出库单" "POST" "/order/insert" '{"type":"OUT","productId":1,"customerId":1,"batchNo":"B20260921001","quantity":10,"unitPrice":15,"remark":"冒烟测试出库"}' "200"

OUT_ORDER_ID=$(curl -s "$BASE/order/findAll" | python3 -c "import sys,json; data=json.load(sys.stdin)['data']; orders=[o for o in data if o.get('remark')=='冒烟测试出库']; print(orders[0]['id'] if orders else '')" 2>/dev/null)
echo "   出库单ID: $OUT_ORDER_ID"

if [ -n "$OUT_ORDER_ID" ]; then
    test_api "审核出库单" "PUT" "/order/approve/$OUT_ORDER_ID" "" "200"
    test_api "完成出库单（触发stockOut）" "PUT" "/order/complete/$OUT_ORDER_ID" "" "200"
fi

# 状态机异常测试
echo ""
echo "⚠️ 状态机异常测试"
if [ -n "$IN_ORDER_ID" ]; then
    test_api "重复完成已 DONE 单据" "PUT" "/order/complete/$IN_ORDER_ID" "" "400"
fi

# 创建一个新单据测试取消
test_api "创建待审核单据" "POST" "/order/insert" '{"type":"IN","productId":2,"memberId":2,"quantity":30,"unitPrice":8,"remark":"测试取消"}' "200"
CANCEL_ORDER_ID=$(curl -s "$BASE/order/findAll" | python3 -c "import sys,json; data=json.load(sys.stdin)['data']; orders=[o for o in data if o.get('remark')=='测试取消']; print(orders[0]['id'] if orders else '')" 2>/dev/null)
if [ -n "$CANCEL_ORDER_ID" ]; then
    test_api "取消待审核单据" "PUT" "/order/cancel/$CANCEL_ORDER_ID" "" "200"
fi

echo ""
echo "================================================"
echo ""

# ============================================================
# 模块六：库存扣减并发安全测试
# ============================================================
echo "📦 模块六：库存扣减安全测试"
echo ""

# 查询当前库存
echo "   当前库存状态:"
curl -s "$BASE/inventory/findAll" | python3 -c "
import sys, json
data = json.load(sys.stdin)['data']
for item in data:
    print(f\"   批次: {item.get('batchNo', '?')}, 数量: {item.get('quantity', 0)}, 状态: {item.get('status', '?')}\")
" 2>/dev/null
echo ""

# 尝试超量出库
echo "⚠️ 超量出库测试（应返回库存不足）"
# 先获取一个库存批次
FIRST_BATCH=$(curl -s "$BASE/inventory/findAll" | python3 -c "
import sys, json
data = json.load(sys.stdin)['data']
for item in data:
    if item.get('status') != '已出库' and float(item.get('quantity', 0)) > 0:
        print(f\"{item['productId']}|{item['batchNo']}|{item['quantity']}\")
        break
" 2>/dev/null)

if [ -n "$FIRST_BATCH" ]; then
    PROD_ID=$(echo "$FIRST_BATCH" | cut -d'|' -f1)
    BATCH_NO=$(echo "$FIRST_BATCH" | cut -d'|' -f2)
    CUR_QTY=$(echo "$FIRST_BATCH" | cut -d'|' -f3)
    OVER_QTY=$(echo "$CUR_QTY + 1000" | bc 2>/dev/null || echo "99999")

    # 创建出库单（超量）
    test_api "创建超量出库单" "POST" "/order/insert" "{\"type\":\"OUT\",\"productId\":$PROD_ID,\"customerId\":1,\"batchNo\":\"$BATCH_NO\",\"quantity\":$OVER_QTY,\"unitPrice\":10,\"remark\":\"超量测试\"}" "200"

    OVER_ORDER_ID=$(curl -s "$BASE/order/findAll" | python3 -c "import sys,json; data=json.load(sys.stdin)['data']; orders=[o for o in data if o.get('remark')=='超量测试']; print(orders[0]['id'] if orders else '')" 2>/dev/null)
    if [ -n "$OVER_ORDER_ID" ]; then
        test_api "审核超量出库单" "PUT" "/order/approve/$OVER_ORDER_ID" "" "200"
        test_api "完成超量出库单（应失败-库存不足）" "PUT" "/order/complete/$OVER_ORDER_ID" "" "400"
    fi
fi

echo ""
echo "================================================"
echo ""

# ============================================================
# 模块七：外键删除保护测试
# ============================================================
echo "📦 模块七：外键删除保护测试"
echo ""

test_api "删除有单据引用的成员（应失败）" "DELETE" "/member/delete/1" "" "400"
test_api "删除有单据引用的客户（应失败）" "DELETE" "/customer/delete/1" "" "400"
test_api "删除有单据引用的产品（应失败）" "DELETE" "/product/delete/1" "" "400"

echo ""
echo "================================================"
echo ""

# ============================================================
# 模块八：前端静态资源测试
# ============================================================
echo "📦 模块八：前端可访问性测试"
echo ""

# 检查前端是否可以构建
echo "检查前端依赖..."
cd d:/workspace/project/project/frontend
if [ -d "node_modules" ]; then
    echo "✅ node_modules 目录存在"
else
    echo "⚠️ node_modules 不存在，需要先 npm install"
fi

echo ""
echo "================================================"
echo ""

# ============================================================
# 测试结果汇总
# ============================================================
echo "=========================================="
echo "  📊 冒烟测试结果汇总"
echo "=========================================="
echo ""
echo "  总测试数: $TOTAL"
echo "  ✅ 通过: $PASS"
echo "  ❌ 失败: $FAIL"
echo ""

if [ $FAIL -eq 0 ]; then
    echo "  🎉 所有测试通过！系统基本可用。"
else
    echo "  ⚠️ 有 $FAIL 个测试失败，请检查上述失败项。"
fi
echo ""
echo "=========================================="
