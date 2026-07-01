package lyons.gui.panel;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;

import lyons.entity.Goods;
import lyons.gui.util.DialogUtil;
import lyons.gui.util.InputValidator;
import lyons.service.GoodsService;

/**
 * 修改商品对话框
 */
public final class GoodsEditDialog extends JDialog
{
	private static final long serialVersionUID = 1L;

	private final GoodsService goodsService;
	private final Goods goods;
	private final JComboBox<String> fieldCombo = new JComboBox<String>(
			new String[] { "更改商品-名称", "更改商品-价格", "更改商品-数量" });
	private final CardLayout cardLayout = new CardLayout();
	private final JPanel valuePanel = new JPanel(cardLayout);
	private final JTextField nameField;
	private final JTextField priceField;
	private final JSpinner quantitySpinner;
	private boolean saved;

	public GoodsEditDialog(java.awt.Frame owner, GoodsService goodsService, Goods goods)
	{
		super(owner, "更改商品", true);
		this.goodsService = goodsService;
		this.goods = goods;
		nameField = new JTextField(goods.getGname(), 16);
		priceField = new JTextField(String.format("%.2f", goods.getGprice()), 10);
		quantitySpinner = new JSpinner(new SpinnerNumberModel(goods.getGnum(), 0, 99999, 1));
		setSize(380, 240);
		setLocationRelativeTo(owner);
		setLayout(new BorderLayout(8, 8));

		JPanel form = new JPanel(new GridBagLayout());
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(6, 8, 6, 8);
		gbc.anchor = GridBagConstraints.WEST;
		gbc.fill = GridBagConstraints.HORIZONTAL;

		gbc.gridx = 0;
		gbc.gridy = 0;
		form.add(new JLabel("修改项:"), gbc);
		gbc.gridx = 1;
		fieldCombo.addActionListener(e -> showFieldPanel());
		form.add(fieldCombo, gbc);

		gbc.gridx = 0;
		gbc.gridy = 1;
		gbc.gridwidth = 2;
		valuePanel.add(nameField, "NAME");
		valuePanel.add(priceField, "PRICE");
		valuePanel.add(quantitySpinner, "QUANTITY");
		form.add(valuePanel, gbc);

		add(form, BorderLayout.CENTER);
		add(buildButtonPanel(), BorderLayout.SOUTH);
		showFieldPanel();
	}

	private JPanel buildButtonPanel()
	{
		JPanel buttons = new JPanel();
		JButton okBtn = new JButton("确定");
		okBtn.addActionListener(e -> onOk());
		JButton cancelBtn = new JButton("取消");
		cancelBtn.addActionListener(e -> dispose());
		buttons.add(okBtn);
		buttons.add(cancelBtn);
		return buttons;
	}

	private void showFieldPanel()
	{
		int index = fieldCombo.getSelectedIndex();
		if (index == 0)
		{
			cardLayout.show(valuePanel, "NAME");
		} else if (index == 1)
		{
			cardLayout.show(valuePanel, "PRICE");
		} else
		{
			cardLayout.show(valuePanel, "QUANTITY");
		}
	}

	private void onOk()
	{
		int fieldKey = fieldCombo.getSelectedIndex() + 1;
		boolean ok = false;
		switch (fieldKey)
		{
		case 1:
			String name = nameField.getText().trim();
			if (!InputValidator.isNotBlank(name))
			{
				DialogUtil.showError(this, "商品名称不能为空");
				return;
			}
			ok = goodsService.updateGoods(goods.getGid(), 1, name, null, null);
			break;
		case 2:
			Double price = InputValidator.parsePrice(priceField.getText().trim());
			if (price == null)
			{
				DialogUtil.showError(this, "价格格式有误，请保留小数点后两位");
				return;
			}
			ok = goodsService.updateGoods(goods.getGid(), 2, null, price, null);
			break;
		case 3:
			int quantity = (Integer) quantitySpinner.getValue();
			ok = goodsService.updateGoods(goods.getGid(), 3, null, null, quantity);
			break;
		default:
			break;
		}

		if (ok)
		{
			DialogUtil.showInfo(this, "成功更新商品信息至数据库");
			saved = true;
			dispose();
		} else
		{
			DialogUtil.showError(this, "更新商品信息失败");
		}
	}

	public boolean isSaved()
	{
		return saved;
	}
}
