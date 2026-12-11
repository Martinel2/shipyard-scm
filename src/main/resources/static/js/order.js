// 품목 추가 함수
function addItem() {
    const selectedIds = Array.from(document.querySelectorAll('.partId'))
        .map(select => select.value)
        .filter(value => value !== "");


    const div = document.createElement('div');

    div.className = 'item';

    let options = '<option value="">부품 선택</option>';
    if (typeof partList !== 'undefined') {
        partList.forEach(part => {
            // [핵심] 현재 선택된 목록(selectedIds)에 이 부품의 ID가 없을 때만 옵션 추가
            // part.id는 숫자, value는 문자열일 수 있으므로 String()으로 변환하여 비교
            if (!selectedIds.includes(String(part.id))) {
                options += `<option value="${part.id}">${part.name} [${part.spec}]</option>`;
            }
        });
    }

    // 3. HTML 구성
    div.innerHTML = `
        <label>
            <select class="partId">
                ${options}
            </select>
        </label>
        <span>수량:</span> <input type="number" class="qty" value="100">
        <span>단가:</span> <input type="number" class="price" value="1000">
        <button onclick="removeItem(this)" class="btn-danger">삭제</button>
    `;

    document.getElementById('items').appendChild(div);
}

// 품목 삭제 함수
function removeItem(btn) {
    // 최소 1개는 남겨두기 위한 체크 (선택사항)
    const items = document.querySelectorAll('.item');
    if (items.length <= 1) {
        alert("최소 하나의 품목은 있어야 합니다.");
        return;
    }
    btn.parentElement.remove();
}

// 발주 요청 함수
function submitOrder() {
    const msgBox = document.getElementById('resultMessage');
    const submitBtn = document.getElementById('submitBtn');

    // 1. UI 초기화 (로딩 중 표시)
    msgBox.style.display = 'block';
    msgBox.className = ''; // 기존 클래스 제거
    msgBox.style.backgroundColor = '#eee';
    msgBox.style.color = '#333';
    msgBox.innerText = "트랜잭션 처리 중...";
    submitBtn.disabled = true; // 중복 클릭 방지

    // 2. 데이터 수집
    const data = {
        projectId: document.getElementById('projectId').value,
        supplierId: document.getElementById('supplierId').value,
        warehouseId: document.getElementById('warehouseId').value,
        items: []
    };

    // 유효성 검사 플래그
    let isValid = true;

    document.querySelectorAll('.item').forEach(div => {
        const partId = div.querySelector('.partId').value;
        const qty = div.querySelector('.qty').value;
        const price = div.querySelector('.price').value;

        if (!partId || !qty || !price) {
            isValid = false;
        }

        data.items.push({
            partId: partId,
            quantity: qty,
            unitPrice: price
        });
    });

    if (data.items.length === 0) {
        msgBox.className = 'error';
        msgBox.innerText = "최소 하나의 부품을 추가해야 합니다.";
        submitBtn.disabled = false;
        return; // 전송 중단
    }

    if (!isValid) {
        msgBox.className = 'error';
        msgBox.innerText = "모든 품목의 정보를 입력해주세요.";
        submitBtn.disabled = false;
        return;
    }

    // 3. 서버 전송 (Fetch API)
    fetch('/api/order', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(data)
    })
        .then(res => res.text()) // 서버에서 String 메시지 받기
        .then(text => {
            if (text === 'success') {
                // 성공 시 초록색 박스
                msgBox.className = 'success';
                msgBox.innerHTML = "✅ <b>발주 등록 완료!</b><br>납품 기록 생성 및 재고 반영이 성공적으로 수행되었습니다.";
                // 입력 폼 초기화 (선택사항)
                // location.reload();
            } else {
                // 실패 시 빨간색 박스 (에러 메시지 표시)
                msgBox.className = 'error';
                msgBox.innerHTML = "<b>발주 등록 실패 (Rollback됨)</b><br>" + text;
            }
        })
        .catch(err => {
            // 네트워크 에러 등
            msgBox.className = 'error';
            msgBox.innerText = "서버 통신 중 오류가 발생했습니다.";
            console.error(err);
        })
        .finally(() => {
            // 버튼 다시 활성화
            submitBtn.disabled = false;
        });
}