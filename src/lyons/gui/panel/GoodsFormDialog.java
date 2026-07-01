package lyons.gui.panel;

import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;

import lyons.gui.util.DialogUtil;
import lyons.gui.util.InputValidator;
import lyons.service.GoodsService;

/**
 * 添加商品对话框
 */
public final class GoodsFormDialog extends JDialog
{
	private static final long serialVersionUID = 1L;

	private final GoodsService goodsService;
	private final JTextField nameField = new JTextField(16);
	private final JTextField priceField = new JTextField(10);
	private final JSpinner quantitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 99999, 1));
	private boolean saved;

	public GoodsFormDialog(java.awt.Frame owner, GoodsService goodsService)
	{
		super(owner, "添加商品", true);
		this.goodsService = goodsService;
		setSize(360, 220);
		setLocationRelativeTo(owner);
		setLayout(new BorderLayout(8, 8));

		JPanel form = new JPanel(new GridBagLayout());
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(6, 8, 6, 8);
		gbc.anchor = GridBagConstraints.WEST;
		gbc.fill = GridBagConstraints.HORIZONTAL;

		gbc.gridx = 0;
		gbc.gridy = 0;
		form.add(new JLabel("商品名称:"), gbc);
		gbc.gridx = 1;
		form.add(nameField, gbc);

		gbc.gridx = 0;
		gbc.gridy = 1;
		form.add(new JLabel("商品价格:"), gbc);
		gbc.gridx = 1;
		form.add(priceField, gbc);

		gbc.gridx = 0;
		gbc.gridy = 2;
		form.add(new JLabel("商品数量:"), gbc);
		gbc.gridx = 1;
		form.add(quantitySpinner, gbc);

		add(form, BorderLayout.CENTER);
		add(buildButtonPanel(), BorderLayout.SOUTH);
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

	private void onOk()
	{
		String name = nameField.getText().trim();
		if (!InputValidator.isNotBlank(name))
		{
			DialogUtil.showError(this, "商品名称不能为空");
			return;
		}
		Double price = InputValidator.parsePrice(priceField.getText().trim());
		if (price == null)
		{
			DialogUtil.showError(this, "价格格式有误，请保留小数点后两位");
			return;
		}
		int quantity = (Integer) quantitySpinner.getValue();
		if (goodsService.addGoods(name, price, quantity))
		{
			DialogUtil.showInfo(this, "您已成功添加商品到数据库");
			saved = true;
			dispose();
		} else
		{
			DialogUtil.showError(this, "添加商品失败");
		}
	}

	public boolean isSaved()
	{
		return saved;
	}
}
