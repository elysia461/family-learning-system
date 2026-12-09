/* 少儿学习管理系统 · 前端交互（原生 JS，无框架） */
(function () {
  'use strict';

  /* ---------- 提示条自动消失 ---------- */
  function initFlash() {
    var box = document.getElementById('flashes');
    if (!box) return;
    setTimeout(function () {
      box.querySelectorAll('.flash').forEach(function (el, i) {
        setTimeout(function () {
          el.style.transition = 'opacity .3s ease, transform .3s ease';
          el.style.opacity = '0';
          el.style.transform = 'translateY(-4px)';
          setTimeout(function () { el.remove(); }, 320);
        }, i * 120);
      });
    }, 2600);
  }

  /* ---------- 弹层 ---------- */
  function initModals() {
    document.querySelectorAll('[data-modal-open]').forEach(function (btn) {
      btn.addEventListener('click', function () {
        var dlg = document.querySelector(btn.getAttribute('data-modal-open'));
        if (!dlg) return;
        if (btn.dataset.fill) {
          // 把 data-* 填进表单字段（编辑用）
          Object.keys(btn.dataset).forEach(function (key) {
            if (key === 'modalOpen' || key === 'fill') return;
            var field = dlg.querySelector('[name="' + key + '"]');
            if (field) field.value = btn.dataset[key];
          });
        }
        if (typeof dlg.showModal === 'function') dlg.showModal();
        else dlg.setAttribute('open', 'open');
      });
    });
    document.querySelectorAll('[data-modal-close]').forEach(function (btn) {
      btn.addEventListener('click', function () {
        var dlg = btn.closest('dialog');
        if (dlg) dlg.close();
      });
    });
  }

  /* ---------- 危险操作二次确认 ---------- */
  function initConfirm() {
    document.querySelectorAll('form[data-confirm]').forEach(function (form) {
      form.addEventListener('submit', function (ev) {
        if (!window.confirm(form.getAttribute('data-confirm'))) ev.preventDefault();
      });
    });
  }

  /* ---------- 图表统一皮肤 ---------- */
  var INK = '#0d1319', SOFT = '#55616b', FAINT = '#8a959e', HAIR = '#e7eff8', SIGNAL = '#1668b8';

  function chartBase() {
    return {
      color: [SIGNAL, '#c7a253', '#5e6b76', '#0a3f72', '#4e9bd6'],
      textStyle: { color: SOFT, fontFamily: 'Microsoft YaHei, sans-serif', fontSize: 11 },
      grid: { left: 46, right: 24, top: 34, bottom: 34 },
      tooltip: {
        backgroundColor: '#ffffff',
        borderColor: INK,
        borderWidth: 1,
        textStyle: { color: INK, fontSize: 12 },
        extraCssText: 'border-radius:0;box-shadow:none;'
      },
      legend: { icon: 'roundRect', itemWidth: 10, itemHeight: 10, textStyle: { color: SOFT, fontSize: 11 } }
    };
  }

  function axisStyle(extra) {
    return Object.assign({
      axisLine: { lineStyle: { color: '#d5e0ea', width: 1 } },
      axisTick: { show: false },
      axisLabel: { color: FAINT, fontSize: 10.5 },
      splitLine: { lineStyle: { color: HAIR, width: 1, type: 'dashed' } }
    }, extra || {});
  }

  function renderChart(el, optionFactory) {
    if (!el || !window.echarts) return null;
    var chart = echarts.init(el, null, { renderer: 'canvas' });
    chart.setOption(optionFactory(chartBase(), axisStyle));
    window.addEventListener('resize', function () { chart.resize(); });
    return chart;
  }

  window.LM = {
    chartBase: chartBase,
    axisStyle: axisStyle,
    renderChart: renderChart
  };

  /* ---------- 内容超一屏时隐藏角落贴纸，避免压住表格 ---------- */
  function initSticker() {
    var sticker = document.querySelector('.sticker');
    if (!sticker) return;
    var check = function () {
      sticker.style.display =
        document.documentElement.scrollHeight > window.innerHeight + 16 ? 'none' : '';
    };
    check();
    window.addEventListener('resize', check);
  }

  document.addEventListener('DOMContentLoaded', function () {
    initFlash();
    initModals();
    initConfirm();
    initSticker();
  });
})();
