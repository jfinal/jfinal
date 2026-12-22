package com.jfinal.upload;

import org.junit.After;
import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ProgressUploadFileKitTest {

	@After
	public void restoreWhitelist() {
		UploadConfig.setWhitelistEnabled(true);
	}

	@Test
	public void whitelistIsAppliedByDefault() {
		assertTrue(ProgressUploadFileKit.isSafeFile("photo.JPG"));
		assertTrue(ProgressUploadFileKit.isSafeFile("archive.tar.gz"));
		assertFalse(ProgressUploadFileKit.isSafeFile("shell.jsp"));
		assertFalse(ProgressUploadFileKit.isSafeFile("shell.php"));
		assertFalse(ProgressUploadFileKit.isSafeFile("no-extension"));
	}

	@Test
	public void windowsAliasesOfJspAreRejected() {
		assertFalse(ProgressUploadFileKit.isSafeFile("x.jsp::$DATA"));
		assertFalse(ProgressUploadFileKit.isSafeFile("shell.jsp."));
		assertFalse(ProgressUploadFileKit.isSafeFile("shell.jsp "));
		assertFalse(ProgressUploadFileKit.isSafeFile("../dir/shell.jsp."));
		assertFalse(ProgressUploadFileKit.isSafeFile("..\\dir\\shell.jspx"));
		assertFalse(ProgressUploadFileKit.isSafeFile("notes.txt::$DATA"));
	}

	@Test
	public void jspIsStillRejectedWhenWhitelistIsDisabled() {
		UploadConfig.setWhitelistEnabled(false);
		assertTrue(ProgressUploadFileKit.isSafeFile("data.bin"));
		assertFalse(ProgressUploadFileKit.isSafeFile("x.jsp::$DATA"));
		assertFalse(ProgressUploadFileKit.isSafeFile("shell.jspx."));
	}
}
